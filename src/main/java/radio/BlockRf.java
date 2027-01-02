package radio;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import java.util.Locale;

/** 逐方块 RF 穿透衰减：按两台站周围 24 格真实方块材质估算穿透损耗（木板/玻璃/羊毛/树叶透，
 *  原木轻衰，泥土/岩石/水更重，金属最强）；低频损耗更小，更易绕墙传播。 */
public final class BlockRf {
    static final double RADIUS=24;
    private BlockRf(){}

    /** 频率缩放：低频穿墙与绕射能力更强，损耗更小。 */
    static double bandScale(long hz){
        double mhz=Math.max(.5,hz/1e6);
        if(mhz<=2)return .25;
        if(mhz<=7)return .35;
        if(mhz<=14)return .48;
        if(mhz<=30)return .62;
        if(mhz<=54)return .75;
        if(mhz<=148)return .9;
        if(mhz<=450)return 1.0;
        return 1.15;
    }

    /** 单个方块在参考频段的穿透损耗（dB/格，≤450 MHz 参考值，低频按 bandScale 缩放）。 */
    static double blockLoss(BlockState state){
        if(state.isAir())return 0;
        if(!state.getFluidState().isEmpty())return 7.0;          // 水：强吸收
        if(!state.canOcclude())return 0;                          // 草、花、火把、铁轨等不遮挡
        String id=BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if(id.contains("iron_block")||id.contains("gold_block")||id.contains("copper_block")||id.contains("netherite_block")
            ||id.contains("diamond_block")||id.contains("emerald_block")||id.contains("lapis_block")||id.contains("redstone_block")
            ||id.contains("iron_bars")||id.contains("anvil")||id.contains("hopper")||id.contains("cauldron")||id.contains("chain"))
            return 12.0;                                          // 金属
        if(id.contains("leaves")||id.contains("wool")||id.contains("glass")||id.contains("bamboo")||id.contains("scaffolding"))
            return .3;                                            // 树叶/羊毛/玻璃：几乎透射
        if(id.contains("log")||id.contains("wood")||id.contains("stem"))return 1.2;
        if(id.contains("planks")||id.contains("fence")||id.contains("door")||id.contains("slab")||id.contains("stairs"))return .5;
        if(id.contains("dirt")||id.contains("sand")||id.contains("gravel")||id.contains("clay")||id.contains("farmland")
            ||id.contains("mud")||id.contains("soul_soil"))return 3.0;
        if(id.contains("stone")||id.contains("cobble")||id.contains("deepslate")||id.contains("granite")||id.contains("diorite")
            ||id.contains("andesite")||id.contains("tuff")||id.contains("basalt")||id.contains("netherrack")
            ||id.contains("end_stone")||id.contains("obsidian"))return 4.0;
        if(id.contains("brick")||id.contains("terracotta")||id.contains("concrete")||id.contains("quartz")
            ||id.contains("prismarine")||id.contains("purpur"))return 4.5;
        return 2.2;                                               // 其他实心方块
    }

    /** 从站点沿 toward 方向 24 格内累计穿透损耗；每 0.5 格采样一次，按格折算。 */
    static double localLoss(ServerLevel level,Vec3 from,Vec3 toward,long hz){
        Vec3 d=toward.subtract(from);
        if(d.lengthSqr()<1e-4)return 0;
        Vec3 dir=d.normalize();
        double scale=bandScale(hz),sum=0;
        for(double s=.5;s<=RADIUS;s+=.5){
            Vec3 p=from.add(dir.scale(s));
            BlockPos bp=BlockPos.containing(p);
            if(!level.hasChunkAt(bp))break;
            double l=blockLoss(level.getBlockState(bp));
            if(l>0)sum+=l*scale*0.5;
        }
        return Math.min(30,sum);
    }

    /** 链路两端合计穿透损耗（dB）。 */
    public static double penetration(ServerLevel level,Vec3 a,Vec3 b,long hz){
        if(a.distanceToSqr(b)<4)return 0;
        return Math.min(45,localLoss(level,a,b,hz)+localLoss(level,b,a,hz));
    }

    public static double directionLoss(ServerLevel level,Vec3 from,Vec3 dir,long hz){
        return localLoss(level,from,from.add(dir.normalize().scale(RADIUS)),hz);
    }

    public static void register(){
        CommandRegistrationCallback.EVENT.register((dispatcher,registryAccess,environment)->
            dispatcher.register(Commands.literal("hamradio_rf").executes(BlockRf::report)));
    }

    private static int report(com.mojang.brigadier.context.CommandContext<CommandSourceStack> c){
        var src=c.getSource();
        if(!(src.getEntity() instanceof ServerPlayer p)){
            src.sendFailure(Component.literal("[HMR] 只能由玩家执行该调试命令。"));
            return 0;
        }
        ServerLevel level=p.level();
        Vec3 eye=p.getEyePosition(),look=p.getLookAngle();
        long hz=145_500_000L;
        double loss=directionLoss(level,eye,look,hz);
        src.sendSuccess(()->Component.literal(String.format(Locale.ROOT,
                "[HMR] 视线方向 24 格穿透损耗 %.1f dB（按 145.5 MHz 计）——木板/玻璃/羊毛/树叶几乎透，原木轻衰，泥土/岩石/水更重，金属最强；频率越低损耗越小。",
                loss)),false);
        return 1;
    }
}
