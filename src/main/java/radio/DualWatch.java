package radio;

/**
 * Dual-watch state machine modeled after the LOSEHU 132H firmware (losehu/uv-k5-firmware-custom) RxMode / MENU_TDR.
 *
 * <p>Menu modes (matching firmware gSubMenu_RXMode):
 * <ul>
 *   <li>0 主信道接收发射 (MAIN ONLY): RX and TX both stay on the selected main VFO.</li>
 *   <li>1 双信道接收 / 双频响应 (DWR): alternate RX between A and B every 100 ms while idle; lock onto a channel
 *       while receiving; hold 3.6 s after RX/TX before resuming; PTT transmits on the active RX channel while it is
 *       active (responding where you heard it), otherwise on the main TX VFO.</li>
 *   <li>2 主信道发射副信道接收 (XB / cross-band): RX fixed on the secondary VFO, TX always on the main TX VFO.</li>
 *   <li>3 主信道发射双信道接收 (DW): same 100 ms alternating RX and hold timers as mode 1, but PTT always transmits
 *       on the main TX VFO, and after TX returns RX to the main VFO for the 3.6 s hold.</li>
 * </ul>
 *
 * <p>Timers mirror misc.c / scheduler.c in the firmware:
 * countdown only advances while NOT in formal receive, NOT transmitting and NOT monitoring; formal receive freezes
 * the countdown (loaded with 3.6 s on entering receive), so after the other station stops talking there is a full
 * 3.6 s listen window before alternating resumes. A short squelch blip without valid decode uses a 1.0 s window.
 */
public final class DualWatch {
    public static final int MAIN_ONLY = 0, DUAL_RESPOND = 1, CROSS_BAND = 2, MAIN_TX_DUAL_RX = 3;

    public static final long TOGGLE_MS = 100;
    public static final long AFTER_RX_BLIP_MS = 1000;
    public static final long AFTER_RX_MS = 3600;
    public static final long AFTER_TX_MS = 3600;
    /** Voice packets arrive every 20 ms; if no valid packet arrives for this long, formal RX is considered ended. */
    private static final long RX_GAP_END_MS = 120;

    private boolean listenB;
    private boolean rxVfoActive;
    private boolean alternating = true;
    private long remainMs = TOGGLE_MS;
    private long lastTickMs = Long.MIN_VALUE;
    long lastTouchMs;
    private long lastRxPacketMs = Long.MIN_VALUE;
    private boolean formalRx;
    private boolean lastActiveB, hasLastActive;

    public static boolean validMode(int m) { return m >= 0 && m <= 3; }

    public static String shortLabel(int mode) {
        return switch (mode) {
            case DUAL_RESPOND -> "DWR 双频响应";
            case CROSS_BAND -> "XB 主发副收";
            case MAIN_TX_DUAL_RX -> "DW 主发双收";
            default -> "主信道收发";
        };
    }

    /** Current listening slot: 0 = VFO A (hz), 1 = VFO B (second). */
    public int listenSlot(int mode, boolean mainB) {
        if (mode == MAIN_ONLY) return mainB ? 1 : 0;
        if (mode == CROSS_BAND) return mainB ? 0 : 1;
        return listenB ? 1 : 0;
    }

    /** Advances timers. Call regularly (e.g. once per server tick) with monotonic time in milliseconds. */
    public void tick(long nowMs, int mode, boolean mainB, boolean transmitting) {
        long dt = lastTickMs == Long.MIN_VALUE ? 50 : Math.clamp(nowMs - lastTickMs, 0L, 1000L);
        lastTickMs = nowMs;
        lastTouchMs = nowMs;

        if (mode == MAIN_ONLY) {
            listenB = mainB;
            rxVfoActive = true;
            alternating = false;
            formalRx = false;
            remainMs = AFTER_RX_MS;
            return;
        }
        if (mode == CROSS_BAND) {
            listenB = !mainB;
            rxVfoActive = false;
            alternating = false;
            formalRx = false;
            return;
        }
        if (transmitting) {
            formalRx = false;
            alternating = false;
            remainMs = AFTER_TX_MS;
            return;
        }
        if (formalRx) {
            if (nowMs - lastRxPacketMs <= RX_GAP_END_MS) {
                remainMs = AFTER_RX_MS;
                return; // countdown frozen while receiving (scheduler.c: FUNCTION_RECEIVE excluded)
            }
            formalRx = false; // station stopped talking; remaining 3.6 s hold window starts counting down now
        }
        remainMs -= dt;
        if (remainMs <= 0) {
            alternate();
        }
    }

    private void alternate() {
        listenB = !listenB;
        alternating = true;
        rxVfoActive = false; // cleared in APP_Update after DualwatchAlternate()
        remainMs = TOGGLE_MS;
        formalRx = false;
    }

    /**
     * Reports squelch activity heard on the CURRENT listen slot during route().
     * effective = true when the signal passes demodulation SNR/squelch requirements (enters formal RECEIVE).
     */
    public void noteSignal(long nowMs, int mode, boolean effective) {
        if (mode == MAIN_ONLY || mode == CROSS_BAND) return;
        lastTickMs = nowMs;
        lastTouchMs = nowMs;
        if (effective) {
            formalRx = true;
            alternating = false;
            remainMs = AFTER_RX_MS;
            lastRxPacketMs = nowMs;
            lastActiveB = listenB;
            hasLastActive = true;
            // APP_StartListening sets gRxVfoIsActive = true only when CROSS_BAND_RX_TX is OFF (mode 1).
            if (mode == DUAL_RESPOND) rxVfoActive = true;
        } else if (!formalRx) {
            // CheckForIncoming initial blip before signal confirmation: 1.0 s listen window.
            alternating = false;
            remainMs = AFTER_RX_BLIP_MS;
        }
    }

    /** PTT pressed: decides which slot to transmit on and locks the post-TX hold window. Returns slot 0 or 1. */
    public int beginTx(int mode, boolean mainB, long nowMs) {
        lastTickMs = nowMs;
        lastTouchMs = nowMs;
        int mainSlot = mainB ? 1 : 0;
        int txSlot = mainSlot;
        if (mode == MAIN_ONLY) {
            listenB = mainB;
            txSlot = mainSlot;
        } else if (mode == CROSS_BAND) {
            // Firmware in XB keeps RX_VFO on secondary even while transmitting on main TX_VFO.
            listenB = !mainB;
            txSlot = mainSlot;
            lastActiveB = mainB;
            hasLastActive = true;
            return txSlot;
        } else if (mode == DUAL_RESPOND) {
            if (rxVfoActive) txSlot = listenB ? 1 : 0;
            else { txSlot = mainSlot; listenB = mainB; }
            rxVfoActive = true;
        } else {
            // MAIN_TX_DUAL_RX: always TX on main, and RX_VFO is pulled back to main for the hold window.
            txSlot = mainSlot;
            listenB = mainB;
            rxVfoActive = true;
        }
        remainMs = AFTER_TX_MS;
        alternating = false;
        formalRx = false;
        lastActiveB = txSlot == 1;
        hasLastActive = true;
        return txSlot;
    }

    /** PTT released: restart the 3.6 s post-transmit hold on the channel just used. */
    public void endTx(int mode, long nowMs) {
        lastTickMs = nowMs;
        lastTouchMs = nowMs;
        if (mode == MAIN_ONLY || mode == CROSS_BAND) return;
        remainMs = AFTER_TX_MS;
        alternating = false;
        formalRx = false;
    }

    /** Immediately snap listen phase to a newly selected mode. */
    public void resetPhase(int mode, boolean mainB, long nowMs) {
        lastTouchMs = nowMs;
        lastTickMs = nowMs;
        formalRx = false;
        rxVfoActive = mode == MAIN_ONLY;
        if (mode == MAIN_ONLY) { listenB = mainB; alternating = false; }
        else if (mode == CROSS_BAND) { listenB = !mainB; alternating = false; }
        else { listenB = mainB; alternating = true; }
        remainMs = TOGGLE_MS;
    }

    void listenBForTest(boolean b) { this.listenB = b; }
    public boolean isAlternating() { return alternating; }
    public boolean isLocked() { return !alternating; }
    public boolean isRxVfoActive() { return rxVfoActive; }
    public boolean inFormalRx() { return formalRx; }
    public boolean lastActiveB() { return lastActiveB; }
    public boolean hasLastActive() { return hasLastActive; }
    public long remainMs() { return Math.max(0, remainMs); }
}
