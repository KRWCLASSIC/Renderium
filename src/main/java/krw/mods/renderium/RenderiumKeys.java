package krw.mods.renderium;

//#if MC >= 260300
//$$ import com.mojang.blaze3d.platform.InputConstants;
//#endif

/**
 * Version-independent key / mouse / modifier constants.
 * Key constants match GLFW on 1.16.5-26.2 and SDL3 {@code InputConstants} scancodes on 26.3+.
 * Mouse buttons (0=left, 1=right, 2=middle) and modifier masks (1=shift, 2=ctrl, 4=alt) are normalized
 * by {@link RenderiumScreen} across GLFW and SDL3.
 */
public final class RenderiumKeys {
    private RenderiumKeys() {}

    // Canonical mouse buttons (normalized across GLFW and 26.3+ SDL3)
    public static final int MOUSE_LEFT = 0;
    public static final int MOUSE_RIGHT = 1;
    public static final int MOUSE_MIDDLE = 2;

    // Canonical modifier bit flags (normalized across GLFW and 26.3+ SDL3)
    public static final int MOD_SHIFT = 1;
    public static final int MOD_CONTROL = 2;
    public static final int MOD_ALT = 4;

    public static int normalizeMouseButton(int mcButton) {
        //#if MC >= 260300
        //$$ if (mcButton == InputConstants.MOUSE_BUTTON_LEFT) return MOUSE_LEFT;
        //$$ if (mcButton == InputConstants.MOUSE_BUTTON_RIGHT) return MOUSE_RIGHT;
        //$$ if (mcButton == InputConstants.MOUSE_BUTTON_MIDDLE) return MOUSE_MIDDLE;
        //#endif
        return mcButton;
    }

    public static int toNativeMouseButton(int renderiumButton) {
        //#if MC >= 260300
        //$$ if (renderiumButton == MOUSE_LEFT) return InputConstants.MOUSE_BUTTON_LEFT;
        //$$ if (renderiumButton == MOUSE_RIGHT) return InputConstants.MOUSE_BUTTON_RIGHT;
        //$$ if (renderiumButton == MOUSE_MIDDLE) return InputConstants.MOUSE_BUTTON_MIDDLE;
        //#endif
        return renderiumButton;
    }

    public static int normalizeModifiers(int mcModifiers) {
        //#if MC >= 260300
        //$$ int out = 0;
        //$$ if ((mcModifiers & 3) != 0) out |= MOD_SHIFT;
        //$$ if ((mcModifiers & 192) != 0) out |= MOD_CONTROL;
        //$$ if ((mcModifiers & 768) != 0) out |= MOD_ALT;
        //$$ return out;
        //#else
        return mcModifiers;
        //#endif
    }

    //#if MC >= 260300
    //$$ public static final int KEY_SPACE = InputConstants.KEY_SPACE;
    //$$
    //$$ public static final int KEY_0 = InputConstants.KEY_0;
    //$$ public static final int KEY_1 = InputConstants.KEY_1;
    //$$ public static final int KEY_2 = InputConstants.KEY_2;
    //$$ public static final int KEY_3 = InputConstants.KEY_3;
    //$$ public static final int KEY_4 = InputConstants.KEY_4;
    //$$ public static final int KEY_5 = InputConstants.KEY_5;
    //$$ public static final int KEY_6 = InputConstants.KEY_6;
    //$$ public static final int KEY_7 = InputConstants.KEY_7;
    //$$ public static final int KEY_8 = InputConstants.KEY_8;
    //$$ public static final int KEY_9 = InputConstants.KEY_9;
    //$$
    //$$ public static final int KEY_A = InputConstants.KEY_A;
    //$$ public static final int KEY_B = InputConstants.KEY_B;
    //$$ public static final int KEY_C = InputConstants.KEY_C;
    //$$ public static final int KEY_D = InputConstants.KEY_D;
    //$$ public static final int KEY_E = InputConstants.KEY_E;
    //$$ public static final int KEY_F = InputConstants.KEY_F;
    //$$ public static final int KEY_G = InputConstants.KEY_G;
    //$$ public static final int KEY_H = InputConstants.KEY_H;
    //$$ public static final int KEY_I = InputConstants.KEY_I;
    //$$ public static final int KEY_J = InputConstants.KEY_J;
    //$$ public static final int KEY_K = InputConstants.KEY_K;
    //$$ public static final int KEY_L = InputConstants.KEY_L;
    //$$ public static final int KEY_M = InputConstants.KEY_M;
    //$$ public static final int KEY_N = InputConstants.KEY_N;
    //$$ public static final int KEY_O = InputConstants.KEY_O;
    //$$ public static final int KEY_P = InputConstants.KEY_P;
    //$$ public static final int KEY_Q = InputConstants.KEY_Q;
    //$$ public static final int KEY_R = InputConstants.KEY_R;
    //$$ public static final int KEY_S = InputConstants.KEY_S;
    //$$ public static final int KEY_T = InputConstants.KEY_T;
    //$$ public static final int KEY_U = InputConstants.KEY_U;
    //$$ public static final int KEY_V = InputConstants.KEY_V;
    //$$ public static final int KEY_W = InputConstants.KEY_W;
    //$$ public static final int KEY_X = InputConstants.KEY_X;
    //$$ public static final int KEY_Y = InputConstants.KEY_Y;
    //$$ public static final int KEY_Z = InputConstants.KEY_Z;
    //$$
    //$$ public static final int KEY_ESCAPE = InputConstants.KEY_ESCAPE;
    //$$ public static final int KEY_ENTER = InputConstants.KEY_RETURN;
    //$$ public static final int KEY_TAB = InputConstants.KEY_TAB;
    //$$ public static final int KEY_BACKSPACE = InputConstants.KEY_BACKSPACE;
    //$$ public static final int KEY_INSERT = InputConstants.KEY_INSERT;
    //$$ public static final int KEY_DELETE = InputConstants.KEY_DELETE;
    //$$ public static final int KEY_RIGHT = InputConstants.KEY_RIGHT;
    //$$ public static final int KEY_LEFT = InputConstants.KEY_LEFT;
    //$$ public static final int KEY_DOWN = InputConstants.KEY_DOWN;
    //$$ public static final int KEY_UP = InputConstants.KEY_UP;
    //$$ public static final int KEY_PAGE_UP = InputConstants.KEY_PAGEUP;
    //$$ public static final int KEY_PAGE_DOWN = InputConstants.KEY_PAGEDOWN;
    //$$ public static final int KEY_HOME = InputConstants.KEY_HOME;
    //$$ public static final int KEY_END = InputConstants.KEY_END;
    //$$
    //$$ public static final int KEY_F1 = InputConstants.KEY_F1;
    //$$ public static final int KEY_F2 = InputConstants.KEY_F2;
    //$$ public static final int KEY_F3 = InputConstants.KEY_F3;
    //$$ public static final int KEY_F4 = InputConstants.KEY_F4;
    //$$ public static final int KEY_F5 = InputConstants.KEY_F5;
    //$$ public static final int KEY_F6 = InputConstants.KEY_F6;
    //$$ public static final int KEY_F7 = InputConstants.KEY_F7;
    //$$ public static final int KEY_F8 = InputConstants.KEY_F8;
    //$$ public static final int KEY_F9 = InputConstants.KEY_F9;
    //$$ public static final int KEY_F10 = InputConstants.KEY_F10;
    //$$ public static final int KEY_F11 = InputConstants.KEY_F11;
    //$$ public static final int KEY_F12 = InputConstants.KEY_F12;
    //$$
    //$$ public static final int KEY_KP_ENTER = InputConstants.KEY_NUMPADENTER;
    //$$
    //$$ public static final int KEY_LSHIFT = InputConstants.KEY_LSHIFT;
    //$$ public static final int KEY_LCONTROL = InputConstants.KEY_LCONTROL;
    //$$ public static final int KEY_LALT = InputConstants.KEY_LALT;
    //$$ public static final int KEY_RSHIFT = InputConstants.KEY_RSHIFT;
    //$$ public static final int KEY_RCONTROL = InputConstants.KEY_RCONTROL;
    //$$ public static final int KEY_RALT = InputConstants.KEY_RALT;
    //#else
    public static final int KEY_SPACE = 32;

    public static final int KEY_0 = 48;
    public static final int KEY_1 = 49;
    public static final int KEY_2 = 50;
    public static final int KEY_3 = 51;
    public static final int KEY_4 = 52;
    public static final int KEY_5 = 53;
    public static final int KEY_6 = 54;
    public static final int KEY_7 = 55;
    public static final int KEY_8 = 56;
    public static final int KEY_9 = 57;

    public static final int KEY_A = 65;
    public static final int KEY_B = 66;
    public static final int KEY_C = 67;
    public static final int KEY_D = 68;
    public static final int KEY_E = 69;
    public static final int KEY_F = 70;
    public static final int KEY_G = 71;
    public static final int KEY_H = 72;
    public static final int KEY_I = 73;
    public static final int KEY_J = 74;
    public static final int KEY_K = 75;
    public static final int KEY_L = 76;
    public static final int KEY_M = 77;
    public static final int KEY_N = 78;
    public static final int KEY_O = 79;
    public static final int KEY_P = 80;
    public static final int KEY_Q = 81;
    public static final int KEY_R = 82;
    public static final int KEY_S = 83;
    public static final int KEY_T = 84;
    public static final int KEY_U = 85;
    public static final int KEY_V = 86;
    public static final int KEY_W = 87;
    public static final int KEY_X = 88;
    public static final int KEY_Y = 89;
    public static final int KEY_Z = 90;

    public static final int KEY_ESCAPE = 256;
    public static final int KEY_ENTER = 257;
    public static final int KEY_TAB = 258;
    public static final int KEY_BACKSPACE = 259;
    public static final int KEY_INSERT = 260;
    public static final int KEY_DELETE = 261;
    public static final int KEY_RIGHT = 262;
    public static final int KEY_LEFT = 263;
    public static final int KEY_DOWN = 264;
    public static final int KEY_UP = 265;
    public static final int KEY_PAGE_UP = 266;
    public static final int KEY_PAGE_DOWN = 267;
    public static final int KEY_HOME = 268;
    public static final int KEY_END = 269;

    public static final int KEY_F1 = 290;
    public static final int KEY_F2 = 291;
    public static final int KEY_F3 = 292;
    public static final int KEY_F4 = 293;
    public static final int KEY_F5 = 294;
    public static final int KEY_F6 = 295;
    public static final int KEY_F7 = 296;
    public static final int KEY_F8 = 297;
    public static final int KEY_F9 = 298;
    public static final int KEY_F10 = 299;
    public static final int KEY_F11 = 300;
    public static final int KEY_F12 = 301;

    public static final int KEY_KP_ENTER = 335;

    public static final int KEY_LSHIFT = 340;
    public static final int KEY_LCONTROL = 341;
    public static final int KEY_LALT = 342;
    public static final int KEY_RSHIFT = 344;
    public static final int KEY_RCONTROL = 345;
    public static final int KEY_RALT = 346;
    //#endif
}
