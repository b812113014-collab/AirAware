import com.example.myapplication.Aqi;
import com.example.myapplication.Cities;
public class TestAqi {
  private static void check(boolean condition){ if(!condition) throw new AssertionError(); }
  public static void main(String[] args) {
    int[] input={-1,0,50,51,100,101,150,151,200,201,300,301};
    String[] labels={"無資料","良好","良好","普通","普通","對敏感族群不健康",
      "對敏感族群不健康","不健康","不健康","非常不健康","非常不健康","危害"};
    for(int i=0;i<input.length;i++) check(Aqi.label(input[i]).equals(labels[i]));
    check(Aqi.number(Double.NaN).equals("—"));
    check(Cities.ALL.length==8);
    for(int i=0;i<Cities.ALL.length;i++) check(Cities.indexOf(Cities.ALL[i].id)==i);
    System.out.println("Passed: 12 AQI boundaries, missing number, 8 city IDs.");
  }
}
