package radio;

import java.util.ArrayList;
import java.util.List;

/** Pure RF coax switch topology helpers (no Minecraft classes, safe for offline unit tests). */
public final class SwitchTopology {
    public record PortLink(String peerSerial, int port) {}

    /** Switch-side links on the selected output channel (0..3); the IN cable uses port -1. */
    public static List<PortLink> selectedOutLinks(List<PortLink> links, int switchCh) {
        var out = new ArrayList<PortLink>();
        int ch = Math.clamp(switchCh, 0, 3);
        for (PortLink l : links) if (l.port() == ch) out.add(l);
        return out;
    }

    public static PortLink inputLink(List<PortLink> links) {
        for (PortLink l : links) if (l.port() < 0) return l;
        return null;
    }

    /**
     * Peer serials reached across a coax_selector: from a radio on IN to the antenna on the selected OUT channel;
     * from an antenna to the radio on IN only when this antenna's channel is currently selected on the switch.
     */
    public static List<String> throughSwitch(boolean ownIsRadio, String mySerial, List<PortLink> switchLinks, boolean switchOn, int switchCh) {
        if (!switchOn) return List.of();
        if (ownIsRadio) {
            var out = selectedOutLinks(switchLinks, switchCh);
            return out.isEmpty() ? List.of() : List.of(out.get(0).peerSerial());
        }
        int myCh = -1;
        for (PortLink sl : switchLinks) if (sl.peerSerial().equals(mySerial)) { myCh = sl.port(); break; }
        if (myCh < 0 || myCh != Math.clamp(switchCh, 0, 3)) return List.of();
        PortLink in = inputLink(switchLinks);
        return in == null ? List.of() : List.of(in.peerSerial());
    }

    private SwitchTopology() {}
}
