package com.boe.epd.scp.image.engine.util;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class MiniLzoUtils {

    private static int doCompress(byte[] in, int inLen, byte[] out, MInt outLen, int[] dict) {
        int inBase = 0;
        int outBase = 0;
        int inEnd = inBase + inLen;
        int ipEnd = inBase + inLen - 8 - 5;
        int state = 1;
        int op = outBase;
        int ii = inBase;
        int ip = inBase + 4;
        int mPos = inBase;
        int mOff = inBase;
        int mLen = 0;
        int dindex = 0;



        label177:
        while (true) {
            label175:
            while (true) {
                label173:
                while (true) {
                    while (true) {
                        label168:
                        while (true) {
                            switch (state) {
                                case 1:
                                    dindex = (33 * (((in[ip + 1 + 2 + 1] & 255) << 6 ^ (in[ip + 1 + 1 + 1] & 255) << 5 ^ (in[ip + 1] & 255) << 5 ^ in[ip] & 255) >> 5) & 16383);
                                    mPos = dict[dindex];
                                    mPos = ip - (ip - mPos);
                                    if (mPos > inBase && (mOff = ip - mPos) > 0 && mOff <= 49151) {
                                        if (mOff > 2048 && in[mPos + 3] != in[ip + 3]) {
                                            dindex = dindex & 2047 ^ 8223;
                                            mPos = dict[dindex];
                                            if (mPos >= inBase && (mOff = ip - mPos) > 0 && mOff <= 49151) {
                                                if (mOff > 2048 && in[mPos + 3] != in[ip + 3]) {
                                                    state = 3;
                                                } else {
                                                    state = 2;
                                                }
                                            } else {
                                                state = 3;
                                            }
                                        } else {
                                            state = 2;
                                        }
                                    } else {
                                        state = 3;
                                    }
                                    break;
                                case 2:
                                    if (in[mPos] == in[ip] && in[mPos + 1] == in[ip + 1] && in[mPos + 2] == in[ip + 2]) {
                                        state = 4;
                                        break;
                                    }
                                case 3:
                                    break label173;
                                case 4:
                                    dict[dindex] = ip;
                                    int end;
                                    int tt;
                                    if (ip - ii > 0) {
                                        end = ip - ii;
                                        if (end <= 3) {
                                            out[op - 2] |= (byte) end;
                                        } else if (end <= 18) {
                                            out[op++] = (byte) (end - 3);
                                        } else {
                                            tt = end - 18;

                                            for (out[op++] = 0; tt > 255; out[op++] = 0) {
                                                tt -= 255;
                                            }

                                            out[op++] = (byte) tt;
                                        }

                                        do {
                                            out[op++] = in[ii++];
                                            --end;
                                        } while (end > 0);
                                    }

                                    ip += 3;
                                    if (in[mPos + 3] == in[ip++] && in[mPos + 4] == in[ip++] && in[mPos + 5] == in[ip++] && in[mPos + 6] == in[ip++] && in[mPos + 7] == in[ip++] && in[mPos + 8] == in[ip++]) {
                                        end = inEnd;

                                        for (tt = mPos + 8 + 1; ip < end && in[tt] == in[ip]; ++ip) {
                                            ++tt;
                                        }

                                        mLen = ip - ii;
                                        if (mOff <= 16384) {
                                            --mOff;
                                            if (mLen > 33) {
                                                mLen -= 33;
                                                out[op++] = 32;
                                                state = 5;
                                                break;
                                            }

                                            out[op++] = (byte) (32 | mLen - 2);
                                        } else {
                                            mOff -= 16384;
                                            if (mLen <= 9) {
                                                out[op++] = (byte) (16 | (mOff & 16384) >> 11 | mLen - 2);
                                            } else {
                                                mLen -= 9;

                                                for (out[op++] = (byte) (16 | (mOff & 16384) >> 11); mLen > 255; out[op++] = 0) {
                                                    mLen -= 255;
                                                }

                                                out[op++] = (byte) mLen;
                                            }
                                        }

                                        out[op++] = (byte) ((mOff & 63) << 2);
                                        out[op++] = (byte) (mOff >> 6);
                                        state = 7;
                                    } else {
                                        --ip;
                                        mLen = ip - ii;
                                        if (mOff <= 2048) {
                                            --mOff;
                                            out[op++] = (byte) (mLen - 1 << 5 | (mOff & 7) << 2);
                                            out[op++] = (byte) (mOff >> 3);
                                            state = 7;
                                        } else if (mOff <= 16384) {
                                            --mOff;
                                            out[op++] = (byte) (32 | mLen - 2);
                                            state = 6;
                                        } else {
                                            mOff -= 16384;
                                            out[op++] = (byte) (16 | (mOff & 16384) >> 11 | mLen - 2);
                                            state = 6;
                                        }
                                    }
                                    break;
                                case 5:
                                    while (mLen > 255) {
                                        mLen -= 255;
                                        out[op++] = 0;
                                    }

                                    out[op++] = (byte) mLen;
                                case 6:
                                    break label168;
                                case 7:
                                    break label175;
                                default:
                            }
                        }

                        out[op++] = (byte) ((mOff & 63) << 2);
                        out[op++] = (byte) (mOff >> 6);
                        break label175;
                    }
                }

                dict[dindex] = ip++;
                if (ip >= ipEnd) {
                    break label177;
                }

                state = 1;
            }

            ii = ip;
            if (ip >= ipEnd) {
                break;
            }

            state = 1;
        }

        outLen.v = op - outBase;
        return inEnd - ii;
    }

    public static void compress(byte[] in, int inLen, byte[] out, MInt outLen, int[] dict) {
        int inBase = 0;
        int outBase = 0;
        int op = 0;
        int t;


        if (inLen <= 13) {
            t = inLen;
        } else {
            t = doCompress(in, inLen, out, outLen, dict);
            op += outLen.v;
        }

        if (t > 0) {
            int ii = inBase + inLen - t;
            if (op == outBase && t <= 238) {
                out[op++] = (byte) (17 + t);
            } else if (t <= 3) {
                out[op - 2] |= (byte) t;
            } else if (t <= 18) {
                out[op++] = (byte) (t - 3);
            } else {
                int tt = t - 18;

                for (out[op++] = 0; tt > 255; out[op++] = 0) {
                    tt -= 255;
                }

                out[op++] = (byte) tt;
            }

            do {
                out[op++] = in[ii++];
                --t;
            } while (t > 0);
        }

        out[op++] = 17;
        out[op++] = 0;
        out[op++] = 0;
        outLen.v = op - outBase;
    }

    public static class MInt {
        public int v;

        public MInt() {
        }
    }
}
