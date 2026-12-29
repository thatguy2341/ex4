package analysis;

import java.util.*;

import ir.*;

// The control flow graph: node i is the i-th IR command (in program order).
// This is the interface the analysis uses; building the edges (succ) is friend 2's part.
public class Cfg {
    private List<IrCommand> cmds;

    public Cfg(List<IrCommand> cmds){
        this.cmds = cmds;
    }

    // Number of nodes in the graph.
    public int size(){
        return cmds.size();
    }

    // The IR command of node i.
    public IrCommand cmd(int i){
        return cmds.get(i);
    }

    // The node the program starts at.
    public int entry(){
        return 0;
    }

    // Indices of the nodes that can run right after node i.
    // TODO (friend 2): jumps go to their label's node, JumpIfEqToZero goes to i+1 and to its label's node.
    public List<Integer> succ(int i){
        List<Integer> result = new ArrayList<>();
        if (i + 1 < cmds.size()) result.add(i + 1);
        return result;
    }
}
