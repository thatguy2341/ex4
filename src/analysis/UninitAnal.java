package analysis;

import java.util.*;

import ir.*;
import temp.*;

public class UninitAnal {
    // List that holds for each node in the CFG a set of variables that have some kind of path till that node, which they are not initialised in:
    // This is a "may" analysis, starting values for the set of each node is empty, but the first node where it is all variables (but params for functions and such).
    Cfg cfg;
    List<Set<String>> in;

    public UninitAnal(Cfg cfg){
        this.cfg = cfg;
    }

    private String name(Temp t){
        return "$" + t.getSerialNumber();
    }

    // The name as written in the program: "x#1" -> "x" (the "#k" only tells shadowed variables apart).
    private String sourceName(String varName){
        int hash = varName.indexOf('#');
        return hash == -1 ? varName : varName.substring(0, hash);
    }

    // The function that returns out:
    public Set<String> transfer(IrCommand c, Set<String> u){
        Set<String> tempU = new HashSet<>(u); // List of uninitialised variables.

        if (c instanceof IRcommandConstInt) {
            // If variable is initialised to a constant then we can remove it for sure:
            IRcommandConstInt cmd = (IRcommandConstInt) c;
            tempU.remove(name(cmd.getT()));
        }
        else if (c instanceof IrCommandLoad) {
            // this is "load t,x" (load x into t) if x is uninitialised we add t, otherwise remove t:
            IrCommandLoad cmd = (IrCommandLoad) c;
            if(u.contains(cmd.getVarName())) tempU.add(name(cmd.getDst()));
            else tempU.remove(name(cmd.getDst()));
        }
        else if (c instanceof IrCommandStore) {
            // this is "store x,t" (store t at address of x) if t is uninitialised we add x, otherwise remove x:
            IrCommandStore cmd = (IrCommandStore) c;
            if(u.contains(name(cmd.getSrc()))) tempU.add(cmd.getVarName());
            else tempU.remove(cmd.getVarName());
        }
        else if (c instanceof IrCommandAllocate) {
            // this is "alloc x" (alloc memory for new variable x) here we always add x:
            IrCommandAllocate cmd = (IrCommandAllocate) c;
            tempU.add(cmd.getVarName());
        }
        else if (c instanceof IrCommandBinopAddIntegers) {
            // this is "dst = t1 + t2" if one of t1,t2 uninitialsed then add dst, otherwise remove dst:
            IrCommandBinopAddIntegers cmd = (IrCommandBinopAddIntegers) c;
            if(u.contains(name(cmd.t1)) || tempU.contains(name(cmd.t2))) tempU.add(name(cmd.dst));
            else tempU.remove(name(cmd.dst));
        }
        else if (c instanceof IrCommandBinopEqIntegers) {
            // this is "dst = t1 == t2" if one of t1,t2 uninitialsed then add dst, otherwise remove dst:
            IrCommandBinopEqIntegers cmd = (IrCommandBinopEqIntegers) c;
            if(u.contains(name(cmd.t1)) || tempU.contains(name(cmd.t2))) tempU.add(name(cmd.dst));
            else tempU.remove(name(cmd.dst));
        }
        else if (c instanceof IrCommandBinopLtIntegers) {
            // this is "dst = t1 < t2" if one of t1,t2 uninitialsed then add dst, otherwise remove dst:
            IrCommandBinopLtIntegers cmd = (IrCommandBinopLtIntegers) c;
            if(u.contains(name(cmd.t1)) || tempU.contains(name(cmd.t2))) tempU.add(name(cmd.dst));
            else tempU.remove(name(cmd.dst));
        }
        else if (c instanceof IrCommandBinopMulIntegers) {
            // this is "dst = t1 * t2" if one of t1,t2 uninitialsed then add dst, otherwise remove dst:
            IrCommandBinopMulIntegers cmd = (IrCommandBinopMulIntegers) c;
            if(u.contains(name(cmd.t1)) || tempU.contains(name(cmd.t2))) tempU.add(name(cmd.dst));
            else tempU.remove(name(cmd.dst));
        }
        
        return tempU;
    }


    // This is our union function, notice that it is just union, if a veriable can be uninitialised in one path, then it can also be in the merge of paths:
    public boolean join(Set<String> target, Set<String> incoming){
        return target.addAll(incoming); // adds the two sets, returns true if target is changed after the union, helpful to know when to stop chaotic iterations.
    }

    // Our function that actually goes through the CFG and does the analysis.
    // Does this via Chaotic iterations as said in class.
    // Will always end, because always, by definition, adds names and there are finite variables.
    public void run()
    {   
        // pseudo code:
        // in[i] = {} for every node
        // in[entry] = all variable names (collect every Allocate's varName)
        // worklist = all nodes
        // while (worklist not empty):
        //     i   = take a node from the worklist
        //     out = transfer(cfg.cmd(i), in[i])
        //     for each s in cfg.succ(i):
        //         if (join(in[s], out)) put s back in the worklist
        

        // Get all free variables in CFG:
        Set<String> allVars = new HashSet<>();
        for (int i = 0; i < cfg.size(); i++) {
            if (cfg.cmd(i) instanceof IrCommandAllocate) {
                allVars.add(((IrCommandAllocate) cfg.cmd(i)).getVarName());
            }
        }


        // Now let's calculate the in of each nodes:
        in = new ArrayList<>();
        for (int i = 0; i < cfg.size(); i++) in.add(new HashSet<>()); // initialise empty sets.
        in.set(cfg.entry(), allVars);

        // Work list of nodes we still need to iterate through and calculate In for the node (starts as all nodes):
        List<Integer> workList = new ArrayList<>();
        for (int i = 0; i < cfg.size(); i++) workList.add(i);
        
        while(!workList.isEmpty()){
            // calc for the first node in the work list:
            int i = workList.get(0);
            // we will work on it, so we can remove it for now from the work list, if in[i] changes, it will get add back in:
            workList.remove(0);
            
            
            // calculate the out of a node, based on it's command type and the in of the node:
            Set<String> out = transfer(cfg.cmd(i), in.get(i));

            // Go over all the exits from node i, update thier in based on node i out.
            // If there are any changes, add the node to the worklist:
            for(int node : cfg.succ(i)){
                if(join(in.get(node), out)) workList.add(node);
            }

        }
    }

    public TreeSet<String> errors()
    {  
        // pseudo code:
        // for every node i where cfg.cmd(i) is IrCommandLoad(t, x) and x is in in[i]:
        //     add x without its "#k" suffix

        // Create error list, we use TreeSet, because it keeps order (topalogycaly I think?) and also removes duplicates:
        TreeSet<String> errList = new TreeSet<>();
        for(int i = 0; i < cfg.size(); i++){
            IrCommand c = cfg.cmd(i);
            if(c instanceof IrCommandLoad){ // if the IR node is of type y = x, check if x is initialised, if not report error.
                IrCommandLoad load = (IrCommandLoad) c;
                // in.get(i) is the state just BEFORE the load, i.e. when x is read, so if it is there it means x is not initialised yet:
                if(in.get(i).contains(load.getVarName())) errList.add(sourceName(load.getVarName()));
            }
        }

        return errList;
    }
}
