class RLEIterator {
    int[] e;
    int f, v;
    public RLEIterator(int[] encoding) {
        this.f = 0;
        this.v = 1;
        this.e = encoding;
    }
    public int next(int n) {
        while (f < e.length) {
            int temp = e[f];
            e[f] -= n;
            n -= temp;
            if (e[f] > -1)
                return e[v];
            f += 2;
            v += 2;
        }
        return -1;
    }
}
/*
自己寫的:
f = 出現次數freq
v = 數值val
*/