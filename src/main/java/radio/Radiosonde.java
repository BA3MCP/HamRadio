package radio;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;


import java.util.*;

/** Virtual radiosonde balloon: launches from a player, climbs with a slow wind drift, broadcasts
 *  APRS-style telemetry to nearby receivers through their radio panel log, then lands and drops
 *  itself (plus paper) for recovery. Pure server-side state — the client needs nothing new. */
public final class Radiosonde {
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
    public static final int FLIGHT_TICKS = 12000;      // 10 real minutes
    public static final int ASCENT_TICKS = 2400;
    public static final int DESCENT_START = 9600;
    static final double DRIFT_PER_TICK = 0.14;  // ~1700 blocks per flight
    public static final int TELEMETRY_INTERVAL = 200;  // 10 s
    /** 遥测频率：70 cm 波段内（420-450 MHz），电台可直接输入 434.5 MHz 设定收听。 */
    public static final long TELEMETRY_HZ = 434_500_000L;
    static final double DECODE_RANGE = 3000;    // blocks
    static final double BEACON_RANGE = 900;     // 落地信标为低功率发射，解码距离缩短
    public static final int BEACON_TICKS = 24000;   // 落地后信标持续 20 分钟

    public record Sounder(UUID id, String call, String dim, long startTick, double x0, double y0, double z0, boolean landed) {}

    static final Map<UUID, Sounder> ACTIVE = new HashMap<>();
    private static int counter;

    private Radiosonde() {}

    static String launch(ServerPlayer p) {
        if (ACTIVE.size() >= 12) return "同时飞行的探空气球已达上限（12）";
        UUID id = UUID.randomUUID();
        String call = "SONDE-" + (counter++ % 9 + 1);
        var pos = p.position();
        ACTIVE.put(id, new Sounder(id, call, p.level().dimension().identifier().toString(),
                p.level().getGameTime(), pos.x, pos.y, pos.z, false));
        if (p.level().getServer() != null) broadcast(p.level().getServer());
        return "探空气球已放飞（" + call + "）：爬升漂移约 10 分钟；70 cm 电台调到 434.500 MHz（面板底部频率框直接输入 434.5）即可收听遥测，落地后可回收";
    }

    /** Broadcasts active balloons of each player's dimension (within render range) for the client billboard. */
    public static void broadcast(MinecraftServer server) {
        try {
            broadcastInner(server);
        } catch (RuntimeException e) {
            LOGGER.warn("radiosonde broadcast error", e);
        }
    }

    private static void broadcastInner(MinecraftServer server) {
        var byDim = new java.util.HashMap<String, java.util.List<Map<String, Object>>>();
        for (var s : ACTIVE.values()) {
            double t = server.overworld().getGameTime() - s.startTick();
            if (t < 0) continue;
            boolean landed = s.landed() && t >= FLIGHT_TICKS;
            if (!landed && t >= FLIGHT_TICKS) continue;
            var pos = sounderPosFor(s, Math.min(t, FLIGHT_TICKS));
            byDim.computeIfAbsent(s.dim(), k -> new ArrayList<>()).add(Map.of(
                    "x0", s.x0(), "y0", s.y0(), "z0", s.z0(), "start", s.startTick(),
                    "call", s.call(), "x", (double) pos.getX(), "y", (double) pos.getY(), "z", (double) pos.getZ(),
                    "landed", landed));
        }
        for (var p : server.getPlayerList().getPlayers()) {
            if (!ServerPlayNetworking.canSend(p, Packets.State.TYPE)) continue;
            var dim = p.level().dimension().identifier().toString();
            var list = byDim.getOrDefault(dim, List.of());
            ServerPlayNetworking.send(p, new Packets.State("sonde", RadioServer.JSON.toJson(
                    Map.of("dim", dim, "list", list))));
        }
    }

    public static double altitude(double t) {
        if (t < ASCENT_TICKS) return 256.0 * (0.5 - 0.5 * Math.cos(Math.PI * t / ASCENT_TICKS));
        if (t < DESCENT_START) return 256.0;
        double k = (t - DESCENT_START) / (double) (FLIGHT_TICKS - DESCENT_START);
        return 256.0 * (1 - k * k);
    }

    static void tick(MinecraftServer server) {
        if (ACTIVE.isEmpty()) return;
        try {
            tickInner(server);
        } catch (RuntimeException e) {
            LOGGER.warn("radiosonde tick error", e);
        }
    }

    private static void tickInner(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        for (var it = ACTIVE.values().iterator(); it.hasNext();) {
            var s = it.next();
            ServerLevel level = null;
            for (ServerLevel l : server.getAllLevels())
                if (l.dimension().identifier().toString().equals(s.dim())) { level = l; break; }
            if (level == null) continue;
            double t = now - s.startTick();
            if (t >= FLIGHT_TICKS) {
                var landing = landingPos(s, t);
                if (level.isLoaded(landing)) {
                    if (!s.landed()) {
                        int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, landing.getX(), landing.getZ());
                        level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level,
                                landing.getX() + .5, top + 1, landing.getZ() + .5, new ItemStack(HamRadio.ITEMS.get("radiosonde"))));
                        level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level,
                                landing.getX() + .9, top + 1, landing.getZ() + .5, new ItemStack(net.minecraft.world.item.Items.PAPER, 2)));
                        var landedRec = new Sounder(s.id(), s.call(), s.dim(), s.startTick(), s.x0(), s.y0(), s.z0(), true);
                        ACTIVE.put(s.id(), landedRec);
                        s = landedRec;
                    }
                    double beaconT = t - FLIGHT_TICKS;
                    if (beaconT < BEACON_TICKS && ((int) beaconT) % TELEMETRY_INTERVAL == 0) {
                        int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, landing.getX(), landing.getZ());
                        double remain = (BEACON_TICKS - beaconT) / 1200.0;
                        deliver(level, s, new BlockPos(landing.getX(), top + 1, landing.getZ()),
                                String.format(java.util.Locale.ROOT,
                                        "%s 信标：已落地 X %.1f Z %.1f（低功率信标发射中约 %.0f 分钟，可用场强仪定位回收）",
                                        s.call(), landingTrack(s)[0], landingTrack(s)[2], remain),
                                BEACON_RANGE, "探空信标 ");
                    } else if (beaconT >= BEACON_TICKS) {
                        it.remove();
                    }
                }
                continue;
            }
            if (((int) t) % TELEMETRY_INTERVAL == 0) {
                var pos = sounderPosFor(s, t);
                double alt = altitude(t);
                double temp = 18 - alt * 0.055;
                double[] cur = trackFor(s, t);
                double[] ld = landingTrack(s);
                // 遥测含 0.1 格精度坐标与预计落点，落地后按同一公式转入低功率信标
                String text = String.format(java.util.Locale.ROOT,
                        "%s 位置 X %.1f Y %.1f Z %.1f · 高度 %.0f m · 温度 %.1f °C · 气压 %.0f hPa · 预计落点 X %.1f Z %.1f",
                        s.call(), cur[0], cur[1], cur[2], alt, temp, 1013 - alt * 0.12, ld[0], ld[2]);
                deliver(level, s, BlockPos.containing(cur[0], cur[1], cur[2]), text, DECODE_RANGE, "探空遥测 ");
            }
        }
    }

    /** 连续轨迹坐标（不取整）：遥测按 0.1 格精度播报、客户端面板复用同一公式。 */
    public static double[] trackFor(Sounder s, double t) {
        double dx = Math.sin(s.startTick() * .0007 + t * .00021) * DRIFT_PER_TICK * t;
        double dz = Math.cos(s.startTick() * .0006 + t * .00017) * DRIFT_PER_TICK * t;
        return new double[]{s.x0() + dx, s.y0() + altitude(t), s.z0() + dz};
    }

    /** 预计落点（连续坐标，y 取地面由接收端自行判断）。 */
    public static double[] landingTrack(Sounder s) { return trackFor(s, FLIGHT_TICKS); }

    public static BlockPos sounderPosFor(Sounder s, double t) {
        double[] c = trackFor(s, t);
        return BlockPos.containing(c[0], c[1], c[2]);
    }

    private static BlockPos landingPos(Sounder s, double t) {
        var p = sounderPosFor(s, t);
        return new BlockPos(p.getX(), 0, p.getZ());
    }

    /** Delivers a telemetry line to players with a powered APRS radio within decode range. */
    private static void deliver(ServerLevel level, Sounder s, BlockPos pos, String text, double range, String prefix) {
        for (var p : level.players()) {
            if (p.position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(pos)) > range) continue;
            var e = RadioServer.endpoint(p, RadioServer.sessions.get(p.getUUID()));
            if (e == null || !e.hasPower(1)) continue;
            // 接收判定：70 cm 电台调谐到遥测频率（±2.5 kHz）且有 70 cm 兼容天线即可。
            // 此前要求 APRS 模式，而 70 cm 没有 AFSK profile（allowed 拒绝 APRS），遥测根本无人能收。
            if (Math.abs(e.t().rxHz() - TELEMETRY_HZ) > 2500) continue;
            if (e.site(TELEMETRY_HZ, false) == null) continue; // 无 70 cm 天线链路
            e.session().log(prefix + text);
        }
    }
}
