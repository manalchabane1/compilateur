package fg;
import nasm.*;
import util.graph.*;
import java.util.*;
import java.io.*;

public class Fg implements NasmVisitor <Void> {
    public Nasm nasm;
    public Graph graph;
    Map< NasmInst, Node> inst2Node;
    Map< Node, NasmInst> node2Inst;
    Map< String, NasmInst> label2Inst;

    public Fg(Nasm nasm){
	this.nasm = nasm;
	this.inst2Node = new HashMap< NasmInst, Node>();
	this.node2Inst = new HashMap< Node, NasmInst>();
	this.label2Inst = new HashMap< String, NasmInst>();
	this.graph = new Graph();

    // Création des sommets du graphe
        for(NasmInst inst : nasm.sectionText) {
            Node node = graph.newNode();
            inst2Node.put(inst, node);
            node2Inst.put(node, inst);

            // si une instruction est étiquitée, on indique avec label2inst
            if (inst.label != null) {
                label2Inst.put(inst.label.toString(), inst);
            }
        }

        // Création des arcs du graphe
        for(int i = 0; i < nasm.sectionText.size(); i++) {
            NasmInst inst = nasm.sectionText.get(i);
            Node from = inst2Node.get(inst);

            if(inst instanceof NasmJmp) {
                // on fais juste un arc entre l'instruction et le goto
                NasmJmp jmp = (NasmJmp) inst;
                NasmInst to = label2Inst.get(jmp.address.toString());
                graph.addEdge(from, inst2Node.get(to));
            }
            else if(inst instanceof NasmJe) {
                Node to = inst2Node.get(nasm.sectionText.get(i+1));
                graph.addEdge(from, to);
                NasmJe je = (NasmJe) inst;
                NasmInst too = label2Inst.get(je.address.toString());
                graph.addEdge(from, inst2Node.get(too));
            }
            else if(inst instanceof NasmJg) {
                Node to = inst2Node.get(nasm.sectionText.get(i+1));
                graph.addEdge(from, to);
                NasmJg jg = (NasmJg) inst;
                NasmInst too = label2Inst.get(jg.address.toString());
                graph.addEdge(from, inst2Node.get(too));
            }
            else if(inst instanceof  NasmJl) {
                Node to = inst2Node.get(nasm.sectionText.get(i+1));
                graph.addEdge(from, to);
                NasmJl jl = (NasmJl) inst;
                NasmInst too = label2Inst.get(jl.address.toString());
                graph.addEdge(from, inst2Node.get(too));
            }
            else if(inst instanceof  NasmJge) {
                Node to = inst2Node.get(nasm.sectionText.get(i+1));
                graph.addEdge(from, to);
                NasmJge jge = (NasmJge) inst;
                NasmInst too = label2Inst.get(jge.address.toString());
                graph.addEdge(from, inst2Node.get(too));
            }
            else if(inst instanceof NasmJle) {
                Node to = inst2Node.get(nasm.sectionText.get(i+1));
                graph.addEdge(from, to);
                NasmJle jle = (NasmJle) inst;
                NasmInst too = label2Inst.get(jle.address.toString());
                graph.addEdge(from, inst2Node.get(too));
            }
            else if(inst instanceof NasmJne) {
                Node to = inst2Node.get(nasm.sectionText.get(i+1));
                graph.addEdge(from, to);
                NasmJne jne = (NasmJne) inst;
                NasmInst too = label2Inst.get(jne.address.toString());
                graph.addEdge(from, inst2Node.get(too));
            }
            else if(inst instanceof NasmRet) {
                // rien
            } else {
                Node to = inst2Node.get(nasm.sectionText.get(i+1));
                graph.addEdge(from, to);
            }

        }
    }

    public void affiche(String baseFileName){
	String fileName;
	PrintStream out = System.out;

	if (baseFileName != null){
	    try {
		baseFileName = baseFileName;
		fileName = baseFileName + ".fg";
		out = new PrintStream(fileName);
	    }
	    
	    catch (IOException e) {
		System.err.println("Error: " + e.getMessage());
	    }
	}
	
	for(NasmInst nasmInst : nasm.sectionText){
	    Node n = this.inst2Node.get(nasmInst);
	    out.print(n + " : ( ");
	    for(NodeList q=n.succ(); q!=null; q=q.tail) {
		out.print(q.head.toString());
		out.print(" ");
	    }
	    out.println(")\t" + nasmInst);
	}
	
    }
    
    public Void visit(NasmAdd inst){return null;}
    public Void visit(NasmCall inst){return null;}
    public Void visit(NasmDiv inst){return null;}
    public Void visit(NasmJe inst){return null;}
    public Void visit(NasmJle inst){return null;}
    public Void visit(NasmJne inst){return null;}
    public Void visit(NasmMul inst){return null;}
    public Void visit(NasmOr inst){return null;}
    public Void visit(NasmCmp inst){return null;}
    public Void visit(NasmInst inst){return null;}
    public Void visit(NasmJge inst){return null;}
    public Void visit(NasmJl inst){return null;}
    public Void visit(NasmNot inst){return null;}
    public Void visit(NasmPop inst){return null;}
    public Void visit(NasmRet inst){return null;}
    public Void visit(NasmXor inst){return null;}
    public Void visit(NasmAnd inst){return null;}
    public Void visit(NasmJg inst){return null;}
    public Void visit(NasmJmp inst){return null;}
    public Void visit(NasmMov inst){return null;}
    public Void visit(NasmPush inst){return null;}
    public Void visit(NasmSub inst){return null;}
    public Void visit(NasmEmpty inst){return null;}
    public Void visit(NasmInt inst){return null;}
	public Void visit(NasmAddress operand){return null;}
    public Void visit(NasmConstant operand){return null;}
    public Void visit(NasmLabel operand){return null;}
    public Void visit(NasmRegister operand){return null;}
	public Void visit(NasmResb pseudoInst){return null;}
    public Void visit(NasmResw pseudoInst){return null;}
    public Void visit(NasmResd pseudoInst){return null;}
    public Void visit(NasmResq pseudoInst){return null;}
    public Void visit(NasmRest pseudoInst){return null;}
	public Void visit(NasmExpPlus exp){return null;}
	public Void visit(NasmExpMinus exp){return null;}
	public Void visit(NasmExpTimes exp){return null;}
	public Void visit(NasmExp exp){return null;}


}
