package analysis;

import java.util.*;

import ir.*;
import temp.*;

public class UninitAnal {
    // List that holds for each node in the CFG a set of variables that have some kind of path till that node, which they are not initialised in:
    // This is a "may" analysis, starting values for the set of each node is empty, but the first node where it is all variables (but params for functions and such).
    List<Set<String>> in;


    // The function that returns out:
    public Set<String> transfer(IrCommand c, Set<String> u){
        Set<String> tempU = new HashSet<>(u); // List of uninitialised variables.

        if (c instanceof IRcommandConstInt) {
            // If variable is initialised to a constant then we can remove it for sure:
            IRcommandConstInt cmd = (IRcommandConstInt) c;
            tempU.remove(cmd.t);
        }
        else if (c instanceof IrCommandLoad) {
            // this is "load t,x" (load x into t) if x is uninitialised we add t, otherwise remove t:
            IrCommandLoad cmd = (IrCommandLoad) c;
        }
        else if (c instanceof IrCommandStore) {
            // this is "store t,x" (store t at address of x) if t is uninitialised we add x, otherwise remove x:
            IrCommandStore cmd = (IrCommandStore) c;
            // ...
        }
        else if (c instanceof IrCommandAllocate) {
            // this is "alloc x" (alloc memory for new variable x) here we always add x:
            IrCommandAllocate cmd = (IrCommandAllocate) c;
            tempU.add(cmd.x);
        }
        else if (c instanceof IrCommandBinopAddIntegers) {
            // this is "dst = t1 + t2" if one of t1,t2 uninitialsed then add dst, otherwise remove dst:
            IrCommandBinopAddIntegers cmd = (IrCommandBinopAddIntegers) c;
            // ...
        }
        else if (c instanceof IrCommandBinopEqIntegers) {
            // this is "dst = t1 == t2" if one of t1,t2 uninitialsed then add dst, otherwise remove dst:
            IrCommandBinopAddIntegers cmd = (IrCommandBinopAddIntegers) c;
            // ...
        }
        else if (c instanceof IrCommandBinopLtIntegers) {
            // this is "dst = t1 < t2" if one of t1,t2 uninitialsed then add dst, otherwise remove dst:
            IrCommandBinopAddIntegers cmd = (IrCommandBinopAddIntegers) c;
            // ...
        }
        else if (c instanceof IrCommandBinopMulIntegers) {
            // this is "dst = t1 * t2" if one of t1,t2 uninitialsed then add dst, otherwise remove dst:
            IrCommandBinopAddIntegers cmd = (IrCommandBinopAddIntegers) c;
            // ...
        }
        
        

        return tempU;
    }


    // This is our union function, notice that it is just union, if a veriable can be uninitialised in one path, then it can also be in the merge of paths:
    public boolean join(Set<String> target, Set<String> incoming){
        return false;
    }

    // Our function that actually goes through the CFG and does the analysis.
    // Does this via Chaotic iterations as said in class.
    // Will always end, because always, by definition, adds names and there are finite variables.
    public void run()
    {
        // in[i] = {} for every node
        // in[entry] = all variable names (collect every Allocate's varName)
        // worklist = all nodes
        // while (worklist not empty):
        //     i   = take a node from the worklist
        //     out = transfer(cfg.cmd(i), in[i])
        //     for each s in cfg.succ(i):
        //         if (join(in[s], out)) put s back in the worklist
    }
}
