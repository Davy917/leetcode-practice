//自己寫的
class Solution393 {
    public static boolean validUtf8(int[] data) {
        int i = 0;
        while (i < data.length) {
            int c = count(data[i]);
            int range = c + i;
            if (c == 1 || c > 4) return false;
            else {
                i++;
                while (i < range){
                    if (i >= data.length|| count(data[i]) != 1) return false;
                    i++;
                }
            }
        }
        return true;
    }
    public static int count(int num){
        int k = 0, i = 7;
        while (i >= 0) {
            if(num >= 128) k++;
            else break;
            num = (num << 1) & 255;
            i--;
        }
        return k;
    }
}
