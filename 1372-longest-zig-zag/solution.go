package main

import "gopractice/datastructure/Tree"

type TreeNode = Tree.TreeNode

var ans int

func longestZigZag(root *TreeNode) int {
	ans = 0
	zig(root, 0)
	return ans
}
func zig(node *TreeNode, cur int) {
	if node == nil {
		ans = max(ans, cur-1)
		return
	}
	zag(node.Left, cur+1)
	zig(node.Right, 1)
}
func zag(node *TreeNode, cur int) {
	if node == nil {
		ans = max(ans, cur-1)
		return
	}
	zig(node.Right, cur+1)
	zag(node.Left, 1)
}

/*
自己寫的
zig只負責往右走, zig要往左走只能調用zag
zag只負責往左走, zag要往右走只能調用zig

利用此規則達到交錯走訪
*/
