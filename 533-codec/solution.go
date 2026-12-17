package main

import (
	"strconv"
	"strings"
)

type Codec struct {
	bucket map[int]string
	i      int
}

func Constructor() Codec {
	return Codec{map[int]string{}, 0}
}

func (this *Codec) encode(longUrl string) string {
	this.i++
	this.bucket[this.i] = longUrl
	return "http://tinyurl.com/" + strconv.Itoa(this.i)
}

func (this *Codec) decode(shortUrl string) string {
	i := strings.LastIndexByte(shortUrl, '/')
	key, _ := strconv.Atoi(shortUrl[i+1:])
	return this.bucket[key]
}
