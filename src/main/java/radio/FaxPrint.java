package radio;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/** 传真打印：把客户端 SSTV 接收图打印成 128×128 全分辨率地图，每张消耗 1 张纸。
 *  颜色量化到原版地图调色板（64 色 × 4 亮度档），离线可用、不落盘原始图像。 */
public final class FaxPrint {
    static final int SIDE=128;
    private static final int[] PALETTE=new int[256];
    static { for(int v=1;v<256;v++)PALETTE[v]=MapColor.getColorFromPackedId(v)&0xFFFFFF; }
    private FaxPrint(){}

    static void accept(ServerPlayer p, byte[] rgb){
        if(rgb==null||rgb.length!=SIDE*SIDE*3)return;
        if(!consumePaper(p)){p.sendSystemMessage(Component.literal("[HMR] 打印传真地图需要 1 张纸。"));return;}
        ServerLevel level=p.level();
        var data=MapItemSavedData.createFresh(p.getX(),p.getZ(),(byte)0,false,false,level.dimension());
        for(int y=0;y<SIDE;y++)for(int x=0;x<SIDE;x++){
            int i=(y*SIDE+x)*3;
            int r=rgb[i]&255,g=rgb[i+1]&255,b=rgb[i+2]&255;
            int best=8,bestD=Integer.MAX_VALUE;
            for(int v=1;v<256;v++){
                int c=PALETTE[v],dr=((c>>16)&255)-r,dg=((c>>8)&255)-g,db=(c&255)-b;
                int d=dr*dr+dg*dg+db*db;
                if(d<bestD){bestD=d;best=v;if(d==0)break;}
            }
            data.setColor(x,y,(byte)best);
        }
        var id=level.getFreeMapId();
        level.setMapData(id,data);
        var stack=new ItemStack(Items.FILLED_MAP);
        stack.set(DataComponents.MAP_ID,id);
        if(!p.addItem(stack))p.drop(stack,false);
        p.sendSystemMessage(Component.literal("[HMR] 传真地图已打印（128×128，消耗 1 张纸）。"));
    }

    private static boolean consumePaper(ServerPlayer p){
        var inv=p.getInventory();
        for(int i=0;i<inv.getContainerSize();i++){
            var s=inv.getItem(i);
            if(s.is(Items.PAPER)){
                s.shrink(1);
                inv.setChanged();
                return true;
            }
        }
        return false;
    }
}
