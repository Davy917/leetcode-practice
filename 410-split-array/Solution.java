import java.util.Arrays;

class Solution410 {
    public static int splitArray(int[] nums, int k) {
        int l = Arrays.stream(nums).max().getAsInt(), r = Arrays.stream(nums).sum();
        while (l < r){
            int m = (l + r) / 2;
            int temp = m, cnt = 0;
            for (int i = -1; i < nums.length - 1; i++){
                if (temp - nums[i + 1] < 0){
                    temp = m - nums[i + 1];
                    cnt++;
                } else if (temp - nums[i + 1] == 0) {
                    temp = m;
                    cnt++;
                } else {
                    temp -= nums[i + 1];
                }
            }
            if (temp != m) cnt++;
            if (cnt <= k)
                r = m;
            else
                l = m + 1;
        }
        return r;
    }

    static void main(String[] args) {
        int[] nums = {7,2,5,10,8};
        System.out.println("Ans = " + splitArray(nums, 2));
    }
}
/*
AI提示答案必鎖定在[10, 32], 先假設 m = (l + r) / 2 = 21
先假設 21 就是答案, 二分如下:

對此區間做二分:
m = 21, 第一段7~5, 第二段10~8, cnt == k
21偏大, 縮小答案區間[10, 21]
m = 15, 第一段7~5, 第二段10, 第三段8, cnt > k
15偏小, 縮小答案區間[16, 21]
m = 18, 第一段7~5, 第二段10~8, cnt == k
18偏大, 縮小答案區間[16, 18]
m = 17, 第一段7~5, 第二段10, 第三段8, cnt > k
17偏小, 縮小答案區間[18, 18]

cnt <= k, m偏大, 左移右邊界
cnt > k, m偏小, 右移左邊界
l, r所處的位置皆可能是答案
l == r, 就已經收斂, return r

for迴圈再簡化:
int cnt = 1, cur = 0;           // cnt: 段數(至少1段), cur: 目前這段的和
for (int x : nums) {
    if (cur + x > m) {          // 放不下 → 開新的一段
        cnt++;
        cur = x;
        if (cnt > k) break;     // 已經超過 k 段, m 太小, 提早結束
    } else {
        cur += x;
    }
}

關鍵是發現答案被鎖在[10, 32]裡, 如果沒有發現這題大概寫不出來, 或發現了但沒有往這個方向深挖大概也寫不出來,
所以除了發現了還不夠, 要在本質上知道這題要用二分查找, 而且要對值做二分而不是下標,
拿到這題的時候要怎麼思考才能夠知道要對值做二分, 而非對下標做二分?

先問：這題能不能對下標做二分？
假設 k=2，「用二分找切割點的下標 i，讓 max(sum[0..i], sum[i+1..n-1]) 最小」。

這個方向有沒有問題？
有的。k=2 勉強能這樣想，但 k=3 就要找兩個切割點，它們不是獨立的——第一刀在哪裡影響第二刀在哪裡。
k 個切割點，根本不是一維有序空間，Binary Search 無從施展。

再想, 題目要的是什麼?
最小化 max(sum1, sum2, ..., sumk)

這個「最小化的目標值」本身是個數字，它一定落在某個範圍內：
下界: max(nums)   ← 最大的單一元素
上界: sum(nums)   ← k=1 時整個數組

這個值的範圍，是不是一個可以二分搜尋的有序空間？能不能「驗證一個候選答案」？
把最佳化問題轉成判斷問題：
與其問「答案是多少」，不如問「答案能不能是 m？」
貪心掃一遍就好：
能不能用 ≤ k 段，讓每段 sum ≤ m？
→ 貪心：能塞就塞，塞不下就切新段，數段數
→ O(n) 解決

發現單調性 → 確認可以二分
不可行 不可行 不可行 | 可行 可行 可行 可行
                    ↑
              找這個邊界 → Binary Search
單調性成立 → 確認要用二分。

推理鏈
1. 能不能對下標做二分？
   → 多個切割點不獨立，不行

2. 題目在最佳化什麼？
   → 一個數值（最大子數組 sum）

3. 這個數值有沒有確定的範圍？
   → 有，[max(nums), sum(nums)]

4. 給定一個候選值，能不能快速驗證可行性？
   → 能，貪心 O(n)

5. 可行性函數是不是單調的？
   → 是，m 越大越可行

6. → 對值做 Binary Search
*/