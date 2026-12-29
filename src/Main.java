   
import java.io.*;
import java.io.PrintWriter;
import java_cup.runtime.Symbol;
import java.util.*;
import ast.*;
import ir.*;
import analysis.*;

public class Main
{
	static final boolean DEBUG_AST = false;
	static public void main(String argv[])
	{
		Lexer l;
		Parser p;
		Symbol s;
		AstDecList ast;
		FileReader fileReader;
		PrintWriter fileWriter = null;
		String inputFileName = argv[0];
		String outputFileName = argv[1];
		
		try
		{
			/********************************/
			/* [1] Initialize a file reader */
			/********************************/
			fileReader = new FileReader(inputFileName);

			/********************************/
			/* [2] Initialize a file writer */
			/********************************/
			fileWriter = new PrintWriter(outputFileName);
			
			/******************************/
			/* [3] Initialize a new lexer */
			/******************************/
			l = new Lexer(fileReader);
			
			/*******************************/
			/* [4] Initialize a new parser */
			/*******************************/
			p = new Parser(l, fileWriter);

			/***********************************/
			/* [5] 3 ... 2 ... 1 ... Parse !!! */
			/***********************************/
			ast = (AstDecList) p.parse().value;
			
			/*************************/
			/* [6] Print the AST ... */
			/*************************/
			if (DEBUG_AST) ast.printMe();

			/**************************/
			/* [7] Semant the AST ... */
			/**************************/
			ast.semantMe();
			
			/**********************/
			/* [8] IR the AST ... */
			/**********************/
			ast.irMe();

			/**********************************************/
			/* [9] Analyse the IR and write the result ... */
			/**********************************************/
			UninitAnal analysis = new UninitAnal(new Cfg(Ir.getInstance().getCommands()));
			analysis.run(); // run the analysis and get the in of each node for the appropriate attribute.
			TreeSet<String> errors = analysis.errors(); // find errors, using the calculated ins.
			fileWriter.print(errors.isEmpty() ? "!OK" : String.join("\n", errors));

			/**************************/
			/* [10] Close output file */
			/**************************/
			fileWriter.close();

			/**************************************/
			/* [11] Finalize AST GRAPHIZ DOT file */
			/**************************************/
			if (DEBUG_AST) AstGraphviz.getInstance().finalizeFile();
    	}
			     
		catch (SemanticException e)
		{
			if (fileWriter != null)
			{
				fileWriter.print("ERROR(" + e.lineNumber + ")");
				fileWriter.close();
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
}


