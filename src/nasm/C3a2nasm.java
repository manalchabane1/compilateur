package nasm;
import java.util.*;
import ts.*;
import c3a.*;

public class C3a2nasm implements C3aVisitor <NasmOperand> {
    private C3a c3a;
    private Nasm nasm;
    private Ts tableGlobale;
    private TsItemFct currentFct;
    private NasmRegister esp;
    private NasmRegister ebp;

    
    public C3a2nasm(C3a c3a, Ts tableGlobale){
	this.c3a = c3a;
	nasm = new Nasm(tableGlobale);
	nasm.setTempCounter(c3a.getTempCounter());

	this.tableGlobale = tableGlobale;
	this.currentFct = null;
	esp = new NasmRegister(-1);
	esp.colorRegister(Nasm.REG_ESP);

	ebp = new NasmRegister(-1);
	ebp.colorRegister(Nasm.REG_EBP);
    }
    
    public Nasm getNasm(){return nasm;}
    
    public NasmOperand getLabelFromC3aInst(C3aInst inst){
	return (inst.label != null) ? inst.label.accept(this) : null;
    }
    
    public NasmOperand visit(C3a c3a){return null;}

    public NasmOperand visit(C3aInstAdd inst){
        NasmOperand label = (inst.label != null) ? inst.label.accept(this) : null;
        NasmOperand oper1 = inst.op1.accept(this);
        NasmOperand oper2 = inst.op2.accept(this);
        NasmOperand dest = inst.result.accept(this);
        nasm.ajouteInst(new NasmMov(label, dest, oper1, ""));
        nasm.ajouteInst(new NasmAdd(null, dest, oper2, ""));
        return null;
    }


    public NasmOperand visit(C3aInstSub inst){
        NasmOperand label = (inst.label != null) ? inst.label.accept(this) : null;
        NasmOperand oper1 = inst.op1.accept(this);
        NasmOperand oper2 = inst.op2.accept(this);
        NasmOperand dest = inst.result.accept(this);
        nasm.ajouteInst(new NasmMov(label, dest, oper1, ""));
        nasm.ajouteInst(new NasmSub(null, dest, oper2, ""));
        return null;
    }

    public NasmOperand visit(C3aInstMult inst){
        NasmOperand label = (inst.label != null) ? inst.label.accept(this) : null;
        NasmOperand oper1 = inst.op1.accept(this);
        NasmOperand oper2 = inst.op2.accept(this);
        NasmOperand dest = inst.result.accept(this);
        nasm.ajouteInst(new NasmMov(label, dest, oper1, ""));
        nasm.ajouteInst(new NasmMul(null, dest, oper2, ""));
        return null;}

    public NasmOperand visit(C3aInstDiv inst){
        NasmOperand label = (inst.label != null) ? inst.label.accept(this) : null;
        NasmOperand oper1 = inst.op1.accept(this);
        NasmOperand oper2 = inst.op2.accept(this);
        NasmOperand dest = inst.result.accept(this);
        nasm.ajouteInst(new NasmMov(label, nasm.newEaxRegister(), oper1, ""));
        nasm.ajouteInst(new NasmDiv(null, oper2, ""));
        nasm.ajouteInst(new NasmMov(label, dest, nasm.newEaxRegister(), ""));
        return null;
    }

    public NasmOperand visit(C3aInstCall inst){
        NasmOperand label = (inst.label != null) ? inst.label.accept(this) : null;
        NasmOperand fct = inst.op1.accept(this);
        NasmOperand dest = inst.result.accept(this);
        nasm.ajouteInst(new NasmSub(null, esp,new NasmConstant(4),""));
        nasm.ajouteInst(new NasmCall(label, fct, ""));

        nasm.ajouteInst(new NasmPop(null, dest, ""));
        nasm.ajouteInst(new NasmAdd(null, esp, new NasmConstant(4), ""));
        return null;
    }

    public NasmOperand visit(C3aInstFBegin inst){
        NasmOperand label = (inst.label != null) ? inst.label.accept(this) : null;
        TsItemFct item = tableGlobale.getFct(inst.label.toString());
        if(item instanceof  TsItemFct) {
            currentFct = item;
        }
        nasm.ajouteInst(new NasmPush(label, ebp, ""));
        nasm.ajouteInst(new NasmMov(null, ebp, esp, ""));
        int taille = currentFct.getTable().getAdrVarCourante();
        if(taille != 0) {
            nasm.ajouteInst(new NasmSub(null, esp, new NasmConstant(taille), ""));
        }
        return null;
    }

    public NasmOperand visit(C3aInst inst){return null;}

    public NasmOperand visit(C3aInstJumpIfLess inst){
        NasmOperand label = (inst.label != null) ? inst.label.accept(this) : null;
        NasmOperand adr = inst.result.accept(this);
        nasm.ajouteInst(new NasmJl(label, adr, ""));
        return null;
    }

    public NasmOperand visit(C3aInstRead inst){
        nasm.ajouteInst(new NasmMov(getLabelFromC3aInst(inst), nasm.newEaxRegister(), new NasmLabel("sinput"), ""));
        nasm.ajouteInst(new NasmCall(null, new NasmLabel("readline"), ""));
        nasm.ajouteInst(new NasmCall(null, new NasmLabel("atoi"), ""));
        nasm.ajouteInst(new NasmMov(null, inst.result.accept(this), nasm.newEaxRegister(), ""));
        return null;}

    public NasmOperand visit(C3aInstAffect inst){
        NasmOperand label = (inst.label != null) ? inst.label.accept(this) : null;
        NasmOperand oper1 = inst.op1.accept(this);
        NasmOperand dest = inst.result.accept(this);
        nasm.ajouteInst(new NasmMov(label, dest, oper1, ""));
        return null;
    }

    public NasmOperand visit(C3aInstFEnd inst){
        NasmOperand label = (inst.label != null) ? inst.label.accept(this) : null;
        int taille = currentFct.getTable().getAdrVarCourante();
        if(taille != 0) {
            nasm.ajouteInst(new NasmAdd(null, esp, new NasmConstant(taille), ""));
        }
        nasm.ajouteInst(new NasmPop(label, ebp,""));
        nasm.ajouteInst(new NasmRet(null, ""));
        return null;}

    public NasmOperand visit(C3aInstJumpIfEqual inst){
        NasmOperand label = (inst.label != null) ? inst.label.accept(this) : null;
        NasmOperand adr = inst.result.accept(this);
        nasm.ajouteInst(new NasmJe(label, adr, ""));
        return null;
    }

    public NasmOperand visit(C3aInstJumpIfNotEqual inst){
        NasmOperand label = (inst.label != null) ? inst.label.accept(this) : null;
        NasmOperand adr = inst.result.accept(this);
        nasm.ajouteInst(new NasmJne(label, adr, ""));
        return null;
    }

    public NasmOperand visit(C3aInstJump inst){
        NasmOperand label = (inst.label != null) ? inst.label.accept(this) : null;
        NasmOperand adr = inst.result.accept(this);
        nasm.ajouteInst(new NasmJmp(label, adr, ""));
        return null;
    }

    public NasmOperand visit(C3aInstParam inst) {
        nasm.ajouteInst(new NasmPush(null, inst.op1.accept(this), ""));
        return null;
    }

    public NasmOperand visit(C3aInstReturn inst){
        NasmOperand label = (inst.label != null) ? inst.label.accept(this) : null;
        NasmOperand oper1 = inst.op1.accept(this);
       // NasmSize NasmSize = nasm.NasmSize.DWORD;
       // nasm.ajouteInst(new NasmMov(label, new NasmAddress(ebp, NasmSize), oper1, ""));
        return null;
    }

    public NasmOperand visit(C3aInstWrite inst){
        NasmOperand oper1 = inst.op1.accept(this);
        nasm.ajouteInst(new NasmMov(getLabelFromC3aInst(inst), nasm.newEaxRegister(), oper1, ""));
        nasm.ajouteInst(new NasmCall(null, new NasmLabel("iprintLF"), ""));
        return null;
    }

    public NasmOperand visit(C3aInstStop inst){return null;}

    public NasmOperand visit(C3aConstant oper){
        return new NasmConstant(oper.val);
    }

    public NasmOperand visit(C3aBooleanConstant oper) {
        return new NasmConstant(oper.val ? 1 : 0);
    }

    public NasmOperand visit(C3aLabel oper){
        return new NasmLabel("l" + oper.number);
    }

    public NasmOperand visit(C3aTemp oper){
        return new NasmRegister(oper.num);
    }

    public NasmOperand visit(C3aVar oper){
        return null;
    }

    public NasmOperand visit(C3aFunction oper){return null;}
    
}
