// 自己寫的
package main

import "strings"

func freqAlphabets(s string) string {
	i, j := 0, 2
	var sb strings.Builder
	for i < len(s) {
		if j < len(s) && s[j] == '#' {
			sb.WriteByte(byte((s[i]-'0')*10 + (s[i+1] - '0') + 96))
			i = j + 1
			j = i + 2
		} else {
			sb.WriteByte(s[i] + 48)
			i++
			j++
		}
	}
	return sb.String()
}
