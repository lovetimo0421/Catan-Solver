import java.util.ArrayList;
import java.util.List;
/**
 * Tool Class for the MinMax Algorithm
 */
public class StateNode {

    public int stateId;
    public List<ActionNode> children;
    public double nodeValue;
    public int playerId;

    public StateNode(int playerId) {
        this.playerId = playerId;
        children = new ArrayList<> ();
    }
}
