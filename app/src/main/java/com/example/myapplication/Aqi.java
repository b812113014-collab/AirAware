package com.example.myapplication;

public final class Aqi {
    private Aqi() {}
    public static String label(int n) {
        if(n<0) return "無資料";
        if(n<=50) return "良好";
        if(n<=100) return "普通";
        if(n<=150) return "對敏感族群不健康";
        if(n<=200) return "不健康";
        if(n<=300) return "非常不健康";
        return "危害";
    }
    public static int color(int n) {
        if(n<0) return 0xFF53676A;
        if(n<=50) return 0xFF167044;
        if(n<=100) return 0xFF8A6500;
        if(n<=150) return 0xFFAD4D0A;
        if(n<=200) return 0xFFB4232A;
        if(n<=300) return 0xFF713780;
        return 0xFF7B1534;
    }
    public static String number(double n) {
        return Double.isNaN(n) ? "—" :
            String.format(java.util.Locale.TAIWAN, "%.1f", n);
    }
}
