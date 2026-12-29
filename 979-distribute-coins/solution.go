// 自己寫的
package main

import "gopractice/datastructure/Tree"

type TreeNode = Tree.TreeNode

func distributeCoins(root *TreeNode) int {
	ans := 0
	var dfs func(Node *TreeNode) int
	dfs = func(Node *TreeNode) int {
		if Node == nil {
			return 0
		}
		need := dfs(Node.Left)
		Node.Val = Node.Val.(int) - need
		ans += AbsInt(need)
		need = dfs(Node.Right)
		Node.Val = Node.Val.(int) - need
		ans += AbsInt(need)
		if Node.Val == 0 {
			return 1
		}
		return 1 - Node.Val.(int)
	}
	dfs(root)
	return ans
}
func AbsInt(x int) int {
	if x < 0 {
		return -x
	}
	return x
}

/*
可以直接把node.val 扣到剩1嗎?
不行

怎麼知道要挪動多少金幣?
走過去才知道

什麼時候挪動金幣?
回程的時候, 因為才知道要挪動多少

示例2:
還沒走到右子樹, 但為什麼左下角會知道要搬動2?
因為它沒有左右子節點

大概會是dfs遍歷整棵樹, 遍歷完return ans

左邊需要幾枚?
走過去看, 需要1枚
給它一枚, ans++
右邊需要幾枚?
走過去看, 需要1枚
給它一枚, ans++

dfs返回型別 int
dfs邊界 node == nil return 0

每個節點都問下個節點:你有沒有需求?, 有需求就由最近的節點補上

如果上個節點有需求呢?
怎麼知道需求來自上方?
因為檢查下方沒有需求, 代表可以把當前節點清到剩1, 需求必來自上方
return 負需求(代表供給, 給到上方)
*/
