package ig;

import fg.*;
import nasm.*;
import util.graph.*;
import util.intset.*;
import java.util.*;
import java.io.*;

public class Ig {
    public Graph graph;
    public FgSolution fgs;
    public int regNb;
    public Nasm nasm;
    public Node int2Node[];
    
    
    public Ig(FgSolution fgs){
	this.fgs = fgs;
 	this.graph = new Graph();
	this.nasm = fgs.nasm;
	this.regNb = this.nasm.getTempCounter();
	this.int2Node = new Node[regNb];
	this.build();
    }
    
    public void build(){
		// création des sommets de graphe d'inteference
		for(int i = 0; i< regNb; i++) {
			int2Node[i] = graph.newNode();
		}
		// parcourir les instrcutions
		for(NasmInst inst : nasm.sectionText) {
			// récupere chaque in et out
			IntSet inset = fgs.in.get(inst);
			IntSet outset = fgs.out.get(inst);

			for(int i = 0; i < regNb; i++) {
				for(int j = i + 1; j < regNb; j++) {
					// deux registres interferent, s'ils sont présents ensemble
					if(inset.isMember(i) && inset.isMember(j)) {
						graph.addNOEdge(int2Node[i], int2Node[j]);
					}
					if(outset.isMember(i) && outset.isMember(j)) {
						graph.addNOEdge(int2Node[i], int2Node[j]);
					}
				}
			}
		}

    }

	public int[] getPrecoloredTemporaries(){
		int[] colour = new int[regNb];

		for (int i = 0; i < regNb; i++){
			colour[i] = Nasm.REG_UNK;
		}
		for (NasmInst inst : nasm.sectionText){
			if (inst.source instanceof NasmRegister){
				NasmRegister r = (NasmRegister) inst.source;
				if (r.color != Nasm.REG_UNK && r.val >= 0 && r.val < regNb){
					colour[r.val] = r.color;
				}
			}
			if (inst.destination instanceof NasmRegister){
				NasmRegister r = (NasmRegister) inst.destination;
				if (r.color != Nasm.REG_UNK && r.val >= 0 && r.val < regNb){
					colour[r.val] = r.color;
				}
			}
		}
		return colour;
	}

	public void allocateRegisters() {
		int[] preColoured = getPrecoloredTemporaries();

		// 4 registres eax, ebx, ecx, edx
		// donc 4 couleurs
		int k = 4;

		ColorGraph cg = new ColorGraph(graph, k, preColoured);
		cg.color();

		for (NasmInst inst : nasm.sectionText) {
			colorOperand(inst.source, cg.color);
			colorOperand(inst.destination, cg.color);
		}
	}

	private void colorOperand(NasmOperand op, int[] colors) {
		if (op == null) return;

		// l'opérande est un registre
		if (op instanceof NasmRegister) {
			NasmRegister r = (NasmRegister) op;
			if (r.color == Nasm.REG_UNK && r.val >= 0 && r.val < regNb) {
				if (colors[r.val] != -1) {
					r.colorRegister(colors[r.val]);
				}
			}
		}

		// cas adresse
		if (op instanceof NasmAddress) {
			for (NasmRegister r : ((NasmAddress) op).val.getRegisters()) {
				if (r.color == Nasm.REG_UNK && r.val >= 0 && r.val < regNb) {
					if (colors[r.val] != -1) {
						r.colorRegister(colors[r.val]);
					}
				}
			}
		}
	}

	public void affiche(String baseFileName){
	String fileName;
	PrintStream out = System.out;
	
	if (baseFileName != null){
	    try {
		baseFileName = baseFileName;
		fileName = baseFileName + ".ig";
		out = new PrintStream(fileName);
	    }
	    
	    catch (IOException e) {
		System.err.println("Error: " + e.getMessage());
	    }
	}
	
	for(int i = 0; i < regNb; i++){
	    Node n = this.int2Node[i];
	    out.print(n + " : ( ");
	    for(NodeList q=n.succ(); q!=null; q=q.tail) {
		out.print(q.head.toString());
		out.print(" ");
	    }
	    out.println(")");
	}
    }
}
	    
    

    
    
