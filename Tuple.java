/**
 * Tool Class for the MinMax Algorithm, implemented by reference to Python Tuples
 * @param <T>
 * @param <K>
 */
public class Tuple<T, K> {

    private T firstElement;

    private K secondElement;

    public Tuple() {

    }

    public Tuple(T firstElement, K secondElement) {
        this.firstElement = firstElement;
        this.secondElement = secondElement;
    }

    public void setFirstElement(T firstElement) {
        this.firstElement = firstElement;
    }

    public void setSecondElement(K secondElement) {
        this.secondElement = secondElement;
    }

    public K getSecondElement() {
        return secondElement;
    }

    public T getFirstElement() {
        return firstElement;
    }
}
