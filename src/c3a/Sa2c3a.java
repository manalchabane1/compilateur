package c3a;
import ts.*;
import sa.*;

public class Sa2c3a extends SaDepthFirstVisitor <C3aOperand> {
    private C3a c3a;
    int indentation;
    public C3a getC3a(){return this.c3a;}

    public Sa2c3a(SaNode root, Ts tableGlobale){
        c3a = new C3a();
        C3aTemp result = c3a.newTemp();
        C3aFunction fct = new C3aFunction(tableGlobale.getFct("main"));
        c3a.ajouteInst(new C3aInstCall(fct, result, ""));
        c3a.ajouteInst(new C3aInstStop(result, ""));
        indentation = 0;

    }

    public void defaultIn(SaNode node)
    {
        //for(int i = 0; i < indentation; i++){System.out.print(" ");}
        //indentation++;
        //System.out.println("<" + node.getClass().getSimpleName() + ">");
    }

    public void defaultOut(SaNode node)
    {
        //indentation--;
        //	for(int i = 0; i < indentation; i++){System.out.print(" ");}
        //	System.out.println("</" + node.getClass().getSimpleName() + ">");
    }


    public C3aOperand visit(SaExpAdd node) throws Exception
    {
        defaultIn(node);
        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);
        C3aOperand result = c3a.newTemp();

        c3a.ajouteInst(new C3aInstAdd(op1, op2, result, ""));
        defaultOut(node);
        return result;
    }

    // EXP -> sub EXP EXP
    public C3aOperand visit(SaExpSub node) throws Exception
    {
        defaultIn(node);
        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);
        C3aOperand result = c3a.newTemp();

        c3a.ajouteInst(new C3aInstSub(op1, op2, result, ""));
        defaultOut(node);
        return result;
    }

    // EXP -> mult EXP EXP
    public C3aOperand visit(SaExpMult node) throws Exception
    {
        defaultIn(node);
        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);
        C3aOperand result = c3a.newTemp();

        c3a.ajouteInst(new C3aInstMult(op1, op2, result, ""));
        defaultOut(node);
        return result;
    }

    // EXP -> div EXP EXP
    public C3aOperand visit(SaExpDiv node) throws Exception
    {
        defaultIn(node);
        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);
        C3aOperand result = c3a.newTemp();

        c3a.ajouteInst(new C3aInstDiv(op1, op2, result, ""));
        defaultOut(node);
        return result;
    }

    // EXP -> inf EXP EXP
    public C3aOperand visit(SaExpInf node) throws Exception
    {
        defaultIn(node);
        C3aLabel suite = c3a.newAutoLabel();
        C3aOperand result = c3a.newTemp();

        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);

        c3a.ajouteInst(new C3aInstAffect(c3a.True, result,""));
        c3a.ajouteInst(new C3aInstJumpIfLess(op1, op2, suite, ""));
        c3a.ajouteInst(new C3aInstAffect(c3a.False, result,  ""));

        c3a.addLabelToNextInst(suite);

        defaultOut(node);
        return result;
    }

    // EXP -> eq EXP EXP
    public C3aOperand visit(SaExpEqual node) throws Exception
    {
        defaultIn(node);
        C3aLabel suite = c3a.newAutoLabel();
        C3aOperand result = c3a.newTemp();

        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);

        c3a.ajouteInst(new C3aInstAffect(c3a.True, result, ""));
        c3a.ajouteInst(new C3aInstJumpIfEqual(op1, op2, suite, ""));
        c3a.ajouteInst(new C3aInstAffect(c3a.False, result, ""));

        c3a.addLabelToNextInst(suite);
        defaultOut(node);
        return result;
    }

    // EXP -> and EXP EXP
    public C3aOperand visit(SaExpAnd node) throws Exception
    {
        defaultIn(node);
        C3aLabel faux = c3a.newAutoLabel();
        C3aLabel suite = c3a.newAutoLabel();
        C3aOperand result = c3a.newTemp();

        C3aOperand op1 = node.getOp1().accept(this);
        c3a.ajouteInst(new C3aInstJumpIfEqual(op1, c3a.False, faux, ""));

        C3aOperand op2 = node.getOp2().accept(this);
        c3a.ajouteInst(new C3aInstJumpIfEqual(op2, c3a.False, faux, ""));

        c3a.ajouteInst(new C3aInstAffect(c3a.True, result, ""));
        c3a.ajouteInst(new C3aInstJump(suite, ""));
        c3a.addLabelToNextInst(faux);
        c3a.ajouteInst(new C3aInstAffect(c3a.False, result,""));
        c3a.addLabelToNextInst(suite);

        defaultOut(node);
        return result;
    }


    // EXP -> or EXP EXP
    public C3aOperand visit(SaExpOr node) throws Exception
    {
        defaultIn(node);
        C3aLabel vrai = c3a.newAutoLabel();
        C3aLabel suite = c3a.newAutoLabel();
        C3aOperand result = c3a.newTemp();

        C3aOperand op1 = node.getOp1().accept(this);
        c3a.ajouteInst(new C3aInstJumpIfEqual(op1, c3a.True, vrai, ""));

        C3aOperand op2 = node.getOp2().accept(this);
        c3a.ajouteInst(new C3aInstJumpIfEqual(op2, c3a.True, vrai, ""));

        c3a.ajouteInst(new C3aInstAffect(c3a.False, result, ""));

        c3a.ajouteInst(new C3aInstJump(suite, ""));

        c3a.addLabelToNextInst(vrai);
        c3a.ajouteInst(new C3aInstAffect(c3a.True, result,""));
        c3a.addLabelToNextInst(suite);
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaExpNot node) throws Exception
    {
        defaultIn(node);
        C3aLabel suite = c3a.newAutoLabel();
        C3aOperand result = c3a.newTemp();

        C3aOperand op = node.getOp1().accept(this);
        c3a.ajouteInst(new C3aInstAffect(c3a.True, result, ""));
        c3a.ajouteInst(new C3aInstJumpIfEqual(op, c3a.False, suite, ""));
        c3a.ajouteInst(new C3aInstAffect(c3a.False, result,""));
        c3a.addLabelToNextInst(suite);
        defaultOut(node);
        return result;
    }

    // EXP -> entier
    public C3aOperand visit(SaExpInt node) throws Exception
    {
        defaultIn(node);
        C3aOperand result = new C3aConstant(node.getVal());
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaVarSimple node) throws Exception
    {
        defaultIn(node);
        C3aOperand result = new C3aVar(node.getTsItem(), null);
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaVarIndicee node) throws Exception
    {
        defaultIn(node);
        C3aOperand index = node.getIndice().accept(this);
        C3aOperand result = new C3aVar(node.getTsItem(), index);
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaExpVar node) throws Exception
    {
        defaultIn(node);
        C3aOperand result = node.getVar().accept(this);
        defaultOut(node);
        return result;
    }

    // EXP -> vrai
    public C3aOperand visit(SaExpVrai node) throws Exception
    {
        defaultIn(node);
        C3aOperand result = c3a.True;
        defaultOut(node);
        return result;
    }

    // EXP -> faux
    public C3aOperand visit(SaExpFaux node) throws Exception
    {
        defaultIn(node);
        C3aOperand result = c3a.False;
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaExpLire node) throws Exception
    {
        defaultIn(node);
        C3aTemp result = c3a.newTemp();
        c3a.ajouteInst(new C3aInstRead(result, ""));
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaInstAffect node) throws Exception
    {
        defaultIn(node);
        C3aOperand lhs = node.getLhs().accept(this);
        C3aOperand rhs = node.getRhs().accept(this);

        c3a.ajouteInst(new C3aInstAffect(rhs, lhs, ""));

        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaInstSi node) throws Exception
    {
        defaultIn(node);
        C3aLabel faux = c3a.newAutoLabel();
        C3aLabel suite = c3a.newAutoLabel();

        C3aOperand test = node.getTest().accept(this);
        c3a.ajouteInst(new C3aInstJumpIfEqual(test, c3a.False, faux, ""));

        if(node.getAlors() != null)
            node.getAlors().accept(this);

        c3a.ajouteInst(new C3aInstJump(suite, ""));
        c3a.addLabelToNextInst(faux);

        if(node.getSinon() != null)
            node.getSinon().accept(this);

        c3a.addLabelToNextInst(suite);
        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaInstTantQue node) throws Exception
    {
        defaultIn(node);
        C3aLabel test = c3a.newAutoLabel();
        C3aLabel suite = c3a.newAutoLabel();

        c3a.addLabelToNextInst(test);
        C3aOperand result = node.getTest().accept(this);
        c3a.ajouteInst(new C3aInstJumpIfEqual(result, c3a.False, suite, ""));

        if(node.getFaire() != null)
            node.getFaire().accept(this);

        c3a.ajouteInst(new C3aInstJump(test, ""));
        c3a.addLabelToNextInst(suite);
        defaultOut(node);
        return null;
    }

    // INST -> ret EXP
    public C3aOperand visit(SaInstRetour node) throws Exception
    {
        defaultIn(node);
        C3aOperand op = node.getVal().accept(this);
        c3a.ajouteInst(new C3aInstReturn(op, ""));
        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaInstEcriture node) throws Exception
    {
        defaultIn(node);
        C3aOperand op = node.getArg().accept(this);
        c3a.ajouteInst(new C3aInstWrite(op, ""));
        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaAppel node) throws Exception
    {
        defaultIn(node);
        SaLExp args = node.getArguments();

        while(args != null) {
            C3aOperand op = args.getTete().accept(this);
            c3a.ajouteInst(new C3aInstParam(op, ""));
            args = args.getQueue();
        }

        C3aTemp result = c3a.newTemp();
        C3aFunction fonc = new C3aFunction(node.tsItem);
        c3a.ajouteInst(new C3aInstCall(fonc, result, ""));
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaExpAppel node) throws Exception
    {
        defaultIn(node);
        C3aOperand result = node.getVal().accept(this);
        defaultOut(node);
        return result;
    }

    // DEC -> fct id LDEC LDEC LINST
    public C3aOperand visit(SaDecFonc node) throws Exception
    {
        defaultIn(node);
        C3aFunction fonc = new C3aFunction(node.tsItem);
        c3a.ajouteInst(new C3aInstFBegin(fonc.getValue(), ""));

        if(node.getParametres() != null) node.getParametres().accept(this);
        if(node.getVariable() != null) node.getVariable().accept(this);
        if(node.getCorps() != null) node.getCorps().accept(this);

        c3a.ajouteInst(new C3aInstFEnd(""));
        defaultOut(node);
        return null;
    }

}
