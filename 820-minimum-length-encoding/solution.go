// 自己寫的
package main

import "strings"

func minimumLengthEncoding(words []string) (result int) {
	unique := map[string]struct{}{}
	for _, word := range words {
		unique[word] = struct{}{}
	}
	for w1 := range unique {
		result += len(w1) + 1
		for w2 := range unique {
			if w2 != w1 && strings.HasSuffix(w2, w1) {
				result -= len(w1) + 1
				break
			}
		}
	}
	return result
}
