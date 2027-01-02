package ast;

import temp.*;
import ir.*;

import types.*;
import symboltable.*;

public class AstVarSimple extends AstVar
{
	/************************/
	/* simple variable name */
	/************************/
	public String name;

	/* Unique IR variable name in name#k format, where k is 
	a running ID that distinguishes shadowed variables */
	public String irName;
	
	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstVarSimple(String name, int lineNumber)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();
	
		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		System.out.format("====================== var -> ID( %s )\n",name);

		/*******************************/
		/* COPY INPUT DATA MEMBERS ... */
		/*******************************/
		this.name = name;
		this.lineNumber = lineNumber;
	}

	/**************************************************/
	/* The printing message for a simple var AST node */
	/**************************************************/
	public void printMe()
	{
		/**********************************/
		/* AST NODE TYPE = AST SIMPLE VAR */
		/**********************************/
		System.out.format("AST NODE SIMPLE VAR( %s )\n",name);

		/*********************************/
		/* Print to AST GRAPHVIZ DOT file */
		/*********************************/
		AstGraphviz.getInstance().logNode(
				serialNumber,
			String.format("SIMPLE\nVAR\n(%s)",name));
	}

	/*****************************************************************/
	/* Semantic check of using a plain name as a variable.           */
	/*****************************************************************/
	public Type semantMe()
	{
		/*************************************************************/
		/* lookup searches innermost scope outward, and inside a     */
		/* class also the superclasses (spec 2.7). The entry's kind  */
		/* tells us if the name is a variable (global, local, param  */
		/* or field); a type or function name used as a variable is */
		/* an error. This replaces the old "type name == name" trick */
		/* now that classes and arrays are entered as TYPE entries.  */
		/*************************************************************/
		SymbolTableEntry e = SymbolTable.getInstance().lookup(name);
		if (e == null || !e.kind.isVariable())
		{
			throw new SemanticException(lineNumber);
		}
		/* Store the unique IR name from the symbol table for shadowing support */
		this.irName = e.irName;
		return e.type;
	}

	public Temp irMe()
	{
		Temp t = TempFactory.getInstance().getFreshTemp();
		/* Load using the unique IR name so shadowed variables stay distinct */
		Ir.getInstance().AddIrCommand(new IrCommandLoad(t, irName));
		return t;
	}
}
