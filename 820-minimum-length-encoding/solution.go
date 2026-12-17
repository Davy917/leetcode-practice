// 自己寫的
package main

import "strings"

func minimumLengthEncoding(words []string) (result int) {
	var set = map[string]struct{}{}
	n := len(words)
	for i := 0; i < n; i++ {
		canBeEncode := false
		for j := 0; j < n; j++ {
			if strings.HasSuffix(words[j], words[i]) {
				_, exist := set[words[i]]
				if len(words[j]) > len(words[i]) || exist {
					canBeEncode = true
				}
			}
		}
		set[words[i]] = struct{}{}
		if !canBeEncode {
			result += len(words[i]) + 1
		}
	}
	return result
}
