package com.example.myapplication;

public final class Cities {
    private Cities() {}
    public static final City[] ALL = {
        new City("taipei","臺北",25.0330,121.5654),
        new City("newtaipei","新北板橋",25.0114,121.4618),
        new City("taoyuan","桃園",24.9937,121.3010),
        new City("hsinchu","新竹",24.8138,120.9675),
        new City("taichung","臺中",24.1477,120.6736),
        new City("tainan","臺南",22.9999,120.2269),
        new City("kaohsiung","高雄",22.6273,120.3014),
        new City("hualien","花蓮",23.9872,121.6016)
    };
    public static int indexOf(String id) {
        for(int i=0;i<ALL.length;i++) if(ALL[i].id.equals(id)) return i;
        return 0;
    }
    public static City byId(String id) { return ALL[indexOf(id)]; }
}
