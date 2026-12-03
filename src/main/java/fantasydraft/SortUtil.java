package fantasydraft;

import java.util.List;

/**
 * My own sorting code. It does not use {@code Collections.sort}, {@code List.sort}, or
 * {@code Arrays.sort}; every comparison goes through {@link Comparable#compareTo(Object)}.
 */
public final class SortUtil {

    private SortUtil() {
        // utility class, not meant to be instantiated
    }

    /**
     * Sorts a list in place with insertion sort. The list ends up in the elements' natural
     * order (for {@link Athlete} and {@link DraftTeam} that means best first).
     *
     * <p>Insertion sort takes each element in turn and shifts larger elements one slot to the
     * right until the correct slot opens up. It is stable, uses O(1) extra space, and runs in
     * O(n^2) time in the average and worst cases (O(n) if the list is already sorted).</p>
     *
     * @param list the list to sort; must not contain {@code null}
     * @param <E>  the element type, which must be comparable to itself
     */
    public static <E extends Comparable<E>> void insertionSort(List<E> list) {
        for (int i = 1; i < list.size(); i++) {
            E key = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).compareTo(key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }
}
