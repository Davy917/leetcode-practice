class Solution443 {
    public int compress(char[] chars) {
        int l = 0, r = 0, m = 0;
        int edge = chars.length;
        while (r < edge){
            m = l + 1;
            if (chars[l] == chars[r]){
                r++;
                if (r == edge && l + 1 < edge)
                    for (char c: String.valueOf(r - l).toCharArray()) chars[m++] = c;
            } else {
                if (r - l > 1){
                    for (char c: String.valueOf(r - l).toCharArray()) chars[m++] = c;
                    System.arraycopy(chars, r, chars, m, chars.length - r);
                }
                edge -= r - m;
                l = m;
                r = m;
            }
        }
        return m;
    }
}
//自己寫的, 待優化