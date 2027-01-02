package ast;

import temp.*;
import ir.*;

import types.*;
import symboltable.*;

public class AstDecList extends AstNode
{
	/****************/
	/* DATA MEMBERS */
	/****************/
	public AstDec head;
	public AstDecList tail;

	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstDecList(AstDec head, AstDecList tail)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		if (tail != null) System.out.print("====================== decs -> dec decs\n");
		if (tail == null) System.out.print("====================== decs -> dec      \n");

		/*******************************/
		/* COPY INPUT DATA MEMBERS ... */
		/*******************************/
		this.head = head;
		this.tail = tail;
		if (head != null) this.lineNumber = head.lineNumber;
	}

	/********************************************************/
	/* The printing message for a declaration list AST node */
	/********************************************************/
	public void printMe()
	{
		System.out.print("AST NODE DEC LIST\n");

		if (head != null) head.printMe();
		if (tail != null) tail.printMe();

		AstGraphviz.getInstance().logNode(
				serialNumber,
			"DEC\nLIST\n");

		if (head != null) AstGraphviz.getInstance().logEdge(serialNumber,head.serialNumber);
		if (tail != null) AstGraphviz.getInstance().logEdge(serialNumber,tail.serialNumber);
	}

	public Type semantMe()
	{
		/*************************************/
		/* RECURSIVELY PRINT HEAD + TAIL ... */
		/*************************************/
		if (head != null) head.semantMe();
		if (tail != null) tail.semantMe();

		return null;
	}

	/* Two passes: emit global variables first in source order,
	 * then emit all remaining declarations such as functions. */
	public Temp irMe()
	{
		/* Pass 1: global variables */
		for (AstDecList it = this; it != null; it = it.tail)
		{
			if (it.head instanceof AstDecVar)
			{
				it.head.irMe();
			}
		}

		/* Pass 2: remaining declarations */
		for (AstDecList it = this; it != null; it = it.tail)
		{
			if (it.head != null && !(it.head instanceof AstDecVar))
			{
				it.head.irMe();
			}
		}

		return null;
	}
}
