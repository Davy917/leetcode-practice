// 自己寫的
package main

func isValidSerialization(preorder string) bool {
	i := 0
	var dfs func() bool
	dfs = func() bool {
		if i >= len(preorder) {
			return false
		}
		if preorder[i] == ',' {
			i++
		}
		if preorder[i] == '#' {
			i++
			return true
		}
		for i < len(preorder) && preorder[i] != ',' {
			i++
		}
		i++
		return dfs() && dfs()
	}
	return dfs() && (i == len(preorder))
}
