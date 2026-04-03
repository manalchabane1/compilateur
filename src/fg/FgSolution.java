package fg;
import util.graph.*;
import nasm.*;
import util.intset.*;
import java.io.*;
import java.util.*;

public class FgSolution {
	int iterNum = 0;
	public Nasm nasm;
	Fg fg;
	public Map<NasmInst, IntSet> use;
	public Map<NasmInst, IntSet> def;
	public Map<NasmInst, IntSet> in;
	public Map<NasmInst, IntSet> out;

	public FgSolution(Nasm nasm, Fg fg) {
		this.nasm = nasm;
		this.fg = fg;
		this.use = new HashMap<NasmInst, IntSet>();
		this.def = new HashMap<NasmInst, IntSet>();
		this.in = new HashMap<NasmInst, IntSet>();
		this.out = new HashMap<NasmInst, IntSet>();

		int size = nasm.getTempCounter();

		// def and use
		for (NasmInst inst : nasm.sectionText) {
			IntSet defSet = new IntSet(nasm.getTempCounter());
			IntSet useSet = new IntSet(nasm.getTempCounter());

			// le cas d'utilisation pour la source
			if (inst.source instanceof NasmRegister && ((NasmRegister) inst.source).isGeneralRegister() && inst.srcUse) {
				useSet.add(((NasmRegister) inst.source).val);
			}

			// le cas de définition pour la source
			if (inst.source instanceof NasmRegister && ((NasmRegister) inst.source).isGeneralRegister() && inst.srcDef) {
				defSet.add(((NasmRegister) inst.source).val);
			}

			// le cas d'utilisation pour la dest
			if (inst.destination instanceof NasmRegister && ((NasmRegister) inst.destination).isGeneralRegister() && inst.destUse) {
				useSet.add(((NasmRegister) inst.destination).val);
			}

			// le cas de définition pour la dest
			if (inst.destination instanceof NasmRegister && ((NasmRegister) inst.destination).isGeneralRegister() && inst.destDef) {
				defSet.add(((NasmRegister) inst.destination).val);
			}

			// le cas ou la source est une adresse [r1 + r2]
			// tous les registres généraux de l'adresse seront utilisées
			if (inst.source instanceof NasmAddress) {
				for (NasmRegister register : ((NasmAddress) inst.source).val.getRegisters()) {
					if (register.isGeneralRegister()) {
						useSet.add(register.val);
					}
				}
			}

			// le cas ou la destination est une adresse [r1 + r2]
			if (inst.destination instanceof NasmAddress) {
				for (NasmRegister register : ((NasmAddress) inst.destination).val.getRegisters()) {
					if (register.isGeneralRegister()) {
						useSet.add(register.val);
					}
				}
			}

			def.put(inst, defSet);
			use.put(inst, useSet);
		}

		for (NasmInst inst : nasm.sectionText) {
			in.put(inst, new IntSet(nasm.getTempCounter()));
			out.put(inst, new IntSet(nasm.getTempCounter()));
		}

		boolean changed;

		do {
			changed = false;
			iterNum++;

			for (NasmInst inst : nasm.sectionText) {

				//anciennes valeurs
				IntSet oldIn = in.get(inst).copy();
				IntSet oldOut = out.get(inst).copy();

				//calcul out(s)
				IntSet newOut = new IntSet(nasm.getTempCounter());

				Node node = fg.inst2Node.get(inst);

				for (NodeList l = node.succ(); l != null; l = l.tail) {
					NasmInst succInst = fg.node2Inst.get(l.head);

					newOut.union(in.get(succInst).copy());
				}

				out.put(inst, newOut);

				//calcul in(s)
				IntSet newIn = out.get(inst).copy();

				newIn.minus(def.get(inst).copy());
				newIn.union(use.get(inst).copy());

				in.put(inst, newIn);

				//test de convergence
				if (!oldIn.equal(newIn) || !oldOut.equal(newOut)) {
					changed = true;
				}
			}
		} while (changed);
	}

    public void affiche(String baseFileName){
	String fileName;
	PrintStream out = System.out;

	if (baseFileName != null){
	    try {
		baseFileName = baseFileName;
		fileName = baseFileName + ".fgs";
		out = new PrintStream(fileName);
	    }
	    
	    catch (IOException e) {
		System.err.println("Error: " + e.getMessage());
	    }
	}
	
	out.println("iter num = " + iterNum);
	for(NasmInst nasmInst : this.nasm.sectionText){
	    out.println("use = "+ this.use.get(nasmInst) + " def = "+ this.def.get(nasmInst) + "\tin = " + this.in.get(nasmInst) + "\t \tout = " + this.out.get(nasmInst) + "\t \t" + nasmInst);
	}
	
    }

}
