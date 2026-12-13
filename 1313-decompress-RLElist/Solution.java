//自己寫的
class Solution1313 {
    public int[] decompressRLElist(int[] nums) {
        int n = nums.length, sum = 0;
        for (int i = 0; i < n; i += 2)
            sum += nums[i];

        int[] result = new int[sum];
        int f = 0, v = 1, cur = 0;
        while(v < n){
            for (int i = cur; i < cur+nums[f]; i++)
                result[i] = nums[v];
            cur+=nums[f];
            f+=2;
            v+=2;
        }
        return result;
    }
}