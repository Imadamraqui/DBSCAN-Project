import java.util.*;

public class StringCluster {
    private List<String> strings = new ArrayList<>();

    public void addString(String s) {
        strings.add(s);
    }

    public List<String> getStrings() {
        return strings;
    }
}