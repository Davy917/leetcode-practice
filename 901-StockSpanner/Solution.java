//自己寫的
import java.util.HashMap;
import java.util.ArrayDeque;

class StockSpanner {
    ArrayDeque<Integer> stack;
    HashMap<Integer, Integer> map;
    public StockSpanner() {
        stack = new ArrayDeque<>();
        map = new HashMap<>();
    }

    public int next(int price) {
        int day = 0;
        while (!stack.isEmpty() && stack.peekLast() <= price)
            day += map.get(stack.pollLast());

        stack.addLast(price);
        map.put(price, day + 1);
        return map.get(stack.peekLast());
    }
}