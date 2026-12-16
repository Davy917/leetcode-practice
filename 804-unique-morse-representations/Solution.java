//自己寫的
import java.util.HashMap;
import java.util.HashSet;

class Solution804 {
    String[] morseCode = {".-","-...","-.-.","-..",".","..-.","--.","....","..",".---","-.-",".-..","--","-.","---",".--.","--.-",".-.","...","-","..-","...-",".--","-..-","-.--","--.."};
    Character[] letters = {'a','b','c','d','e','f','g','h','i','j','k','l','m','n','o','p','q','r','s','t','u','v','w','x','y','z'};
    HashMap<Character, String> pair;
    Solution804(){
        pair = new HashMap<>();
        for (int i = 0; i < 26; i++)
            pair.put(letters[i], morseCode[i]);
    }
    public int uniqueMorseRepresentations(String[] words) {
        var appear = new HashSet<String>();
        for (String word: words){
            String morse = "";
            for (int i = 0; i < word.length(); i++)

                morse += pair.get(word.charAt(i));
            appear.add(morse);
        }
        return appear.size();
    }
}