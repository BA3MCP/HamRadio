package radio;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** 电台扬声器：把电台收到的音频帧转发给电台附近扬声器周围 24 格内的玩家。
 *  扬声器帧的 source 带 0x4000000000000000 标记位，客户端据此无条件播放。 */
public final class SpeakerAudio {
    public static final long SPEAKER_BIT=0x4000000000000000L;
    static final double LINK_RANGE=10;   // 扬声器距电台的最远连线距离
    static final double HEAR_RANGE=24;   // 周围玩家可听范围
    private SpeakerAudio(){}

    static void relay(ServerLevel level, Vec3 radioPos, byte[] data, int mode, long sequence, float gain, float offset){
        if(data==null||data.length==0)return;
        for(var d:Device.loaded(level)){
            if(!d.kind.equals("speaker")||d.burnt)continue;
            BlockPos bp=d.getBlockPos();
            if(bp.distSqr(BlockPos.containing(radioPos))>LINK_RANGE*LINK_RANGE)continue;
            long source=SPEAKER_BIT|(bp.asLong()&0x3FFFFFFFFFFFFFFFL);
            Vec3 center=Vec3.atCenterOf(bp);
            for(ServerPlayer p:level.players()){
                double dist=p.position().distanceTo(center);
                if(dist>HEAR_RANGE)continue;
                if(!ServerPlayNetworking.canSend(p,Packets.ChannelFrame.TYPE))continue;
                float atten=(float)Math.clamp(1.0-dist/(HEAR_RANGE+2),0.12,1.0);
                ServerPlayNetworking.send(p,new Packets.ChannelFrame(data,mode,source,sequence,gain*atten,offset,false));
            }
        }
    }
}
