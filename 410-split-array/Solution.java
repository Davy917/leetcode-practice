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
            if (temp != m){
                cnt++;
            }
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
答案鎖定在[10, 32]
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

---------------------------------------歪掉的思路
先暴力解一次, 再優化
把每種可能都看過一遍, 發現做不太到


假設 k = 2
題目在找, 最小的 max(sum1, sum2)

[7,2,5,10,8]可以拆成k組,有4種拆法
[7],[2,5,10,8], max = 25
[7,2],[5,10,8], max = 23
[7,2,5],[10,8], max = 18
[7,2,5,10],[8], max = 24
return 18

情境:
[9,1,0,0,0,0,0,0], k = 2

[9,1,0,0][0,0,0,0], max(sum1, sum2) = 10, 往右找一定不可能
為什麼往右一定不可能?
1. nums 為非負整數數組, 往右一定導致sum2變小或相等, sum1一定變大或相等
2. max(sum1, sum2)算出來只可能變大或相等不可能變小
k = 3的時候上述還成立嗎?


k必小於等於50
假設k = 50, 要怎麼知道 max(sum1 ~ sum50)是多少?
難不成要sum1~sum50都看過嗎?不可能

規則是否能利用?
max(sum1 ~ sum50)
需要把sum1 ~ sum50都看過一遍嗎
先看過sum(nums)

把問題拆成兩段處理:
找 m = max(sum1, sum2)是一個問題
找到 m 之後, 還要決定往左還是往右

再假設 k = 3
題目在找, 最小的 max(sum1, sum2, sum3)

nums = [7,2,5,10,8]拆成3組,有哪幾種拆法?
sum(nums) = 32
[7,2,5],[10],[8], max = 14
[7,2],[5],[10,8], max = 18
[7],[2],[5,10,8], max = 23

[7],[2,5,10],[8], max = 17
[7],[2,5],[10,8], max = 18
[7,2],[5,10],[8], max = 15
return 14

有什麼規律?
如果可以直接找到max, 其實根本不用管拆法
假設第一個連續子數組為 first[nums[0]], 其它部分要怎麼拆都不管
答案成立時第一個連續子數組可能是
first[nums[0], nums[1], nums[2]]
也可能根本沒變 first[nums[0]]
但有個限制假設 k = 3, 那麼 first.length <= nums.length - (k - 1)
至少要留兩個元素給剩下的連續子數組, 所以第一個連續子數組長度最多只能為3, k-1代表扣掉自己, 剩下的連續子數組個數



以上面這組為例 max = 14 是發生在 first = [7,2,5] 時
sum([7,2,5,10,8]) = 32
sum([7]), max <= 25
sum([7,2]), max <= 23
sum([7,2,5]), max <= 18 (max在遞減, 代表我們在往正確的方向走)
卡到條件n.length <= nums.length - (k - 1)
return sum(nums) - 18

第一個連續子數組 first[]裡面必定有nums[0], 也就是first[nums[0]]
最後一個連續子數組 last[]裡面必定有nums[n-1], 也就是end[nums[n-1]]
其它連續子數組裡面的元素是浮動的, 沒辦法確定有誰, 所以上面的思路才能成立


關鍵突破點, 發現k = 2的推論不夠嚴謹, 開始推論k = 3的情形, 找到規律才有進展
要怎麼知道最小max發生當下first是多少, 知道了first是多少又有什麼意義

可以確定最小 max 發生在first = [7,2,5], 那max是多少要怎麼確定?

最小max一定發生在first.length == nums.length - (k - 1)的時候嗎? 錯

k = 3
nums.length = 8
first.length = 6
22,0,0,0,0,10,11,9
[22,0,0,0,0,10][11][9], max = 32
實際上答案
[22,0,0,0,0][10][11,9], max = 22

[22][0,0,0,0,10][11,9], max = 17
*/


