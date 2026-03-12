import java.util.ArrayList;
import java.util.List;
/**
 * The Actuon Node Class is a tool class for the minimax algorithm that helps record the actions taken.
 */
public class ActionNode {

    public Action nodeAction;
    public List<StateNode> children;
    public double nodeValue;
    public List<Double> probs;

    public ActionNode(Action action) {
        this.nodeAction = action;
        children = new ArrayList<> ();
        probs = new ArrayList<> ();
    }
}
