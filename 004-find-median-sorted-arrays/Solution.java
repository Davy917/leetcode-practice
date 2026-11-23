class Solution4
{
    public static double findMedianSortedArrays(int[] nums1, int[] nums2) {
        if (nums1.length > nums2.length) //使 nums1長度 < nums2長度
        {
            int[] temp = nums1;
            nums1 = nums2;
            nums2 = temp;
        }
        int totalLeft = (nums1.length + nums2.length + 1) / 2;
        int l = 0, r = nums1.length;
        while (l < r) {
            int m1 = (l + r + 1) / 2;
            int m2 = totalLeft - m1;
            if (nums1[m1 - 1] > nums2[m2])
                r = m1 - 1;
            else
                l = m1;
        }
        int m1 = l, m2 = totalLeft - m1; // 迴圈在 l == r 停下， l 就是唯一的答案。把 l 轉成分隔線位置
        int n1LeftMax = m1 == 0 ? Integer.MIN_VALUE : nums1[m1-1];
        int n1RightMin = m1 == nums1.length ? Integer.MAX_VALUE: nums1[m1];
        int n2LeftMax = m2 == 0 ? Integer.MIN_VALUE : nums2[m2-1];
        int n2RightMin = m2 == nums2.length ? Integer.MAX_VALUE : nums2[m2];

        return (nums1.length + nums2.length) % 2 == 1 ? Math.max(n1LeftMax, n2LeftMax) :
                (Math.max(n1LeftMax, n2LeftMax) + Math.min(n1RightMin, n2RightMin)) / 2.0;
    }

    static void main(String[] args) {
        int[] nums1 = {5, 8, 11, 20, 23, 29};
        int[] nums2 = {2, 60};
        System.out.println("Ans = " + findMedianSortedArrays(nums1, nums2));
    }
}
/*
官方解:
分隔線 |

nums1 = ...小 | 大 ...
nums2 = ...小 | 大 ...

同理:
nums1 = ..m1-1 | m1 ..
nums2 = ..m2-1 | m2 ..

必須成立:
nums1[小] <= nums2[大]
nums2[小] <= nums1[大]

同理:
nums1[m1-1] <= nums2[m2]     // nums1 左邊最大 ≤ nums2 右邊最小
nums2[m2-1] <= nums1[m1]     // nums2 左邊最大 ≤ nums1 右邊最小

m1、m2 是分隔線的位置，意思是「這條線左邊有幾個元素」。

舉例:
nums1  =    5   8  11 | 20  23  29        m1 = 3
                    ↑   ↑
            nums1[m1-1] nums1[m1]

nums2  =    2 | 60                        m2 = totalLeft - m1 = 4 - 3 = 1
            ↑   ↑
   nums2[m2-1] nums2[m2]

補充:
r 右邊的位置都不可能是答案，但 r 本身還可能是。
*/

