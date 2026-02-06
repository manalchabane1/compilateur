package sa;
import lParser.analysis.*;
import lParser.node.*;
import util.Type;

public class Sc2sa extends DepthFirstAdapter
{
    private SaNode returnValue;
    private Type returnType;
    private SaProg saRoot = null;

    public void defaultIn(@SuppressWarnings("unused") Node node)
    {
        //System.out.println("<" + node.getClass().getSimpleName() + ">");
    }

    public void defaultOut(@SuppressWarnings("unused") Node node)
    {
        //System.out.println("</" + node.getClass().getSimpleName() + ">");
    }

    public SaProg getRoot()
    {
        return this.saRoot;
    }



    //programme = prog;
    @Override
    public void caseAProgramme(AProgramme node)
    {
        inAProgramme(node);
        node.getProg().apply(this);
        outAProgramme(node);
    }

    public void caseAOuE(AOuE node)
    {
        inAOuE(node);
        // e = {ou} e ou e1
        SaExp op1 = null;
        SaExp op2 = null;

        node.getE().apply(this);
        op1 = (SaExp) this.returnValue;
        node.getE1().apply(this);
        op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpOr(op1, op2);
        outAOuE(node);
    }


    // e= {next2} e1
    @Override
    public void caseANext1E(ANext1E node)
    {
        node.getE1().apply(this);
    }

    public void caseAEtE1(AEtE1 node)
    {
        inAEtE1(node);
        // e1 = {et} e1 et e2
        SaExp op1 = null;
        SaExp op2 = null;

        node.getE1().apply(this);
        op1 = (SaExp) this.returnValue;
        node.getE2().apply(this);
        op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpAnd(op1, op2);
        outAEtE1(node);
    }


    //e1 = {next2} e2
    @Override
    public void caseANext2E1(ANext2E1 node)
    {
        inANext2E1(node);
        node.getE2().apply(this);
        outANext2E1(node);
    }

    public void caseAEgaliteE2(AEgaliteE2 node)
    {
        inAEgaliteE2(node);
        // e2 = {egalité} e2 egale e3
        SaExp op1 = null;
        SaExp op2 = null;

        node.getE2().apply(this);
        op1 = (SaExp) this.returnValue;
        node.getE3().apply(this);
        op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpEqual(op1, op2);
        outAEgaliteE2(node);
    }

    public void caseAInferieurE2(AInferieurE2 node)
    {
        inAInferieurE2(node);
        // e2 = {inferieur} e2 inferieur e3
        SaExp op1 = null;
        SaExp op2 = null;

        node.getE2().apply(this);
        op1 = (SaExp) this.returnValue;
        node.getE3().apply(this);
        op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpInf(op1, op2);
        outAInferieurE2(node);
    }



    //e2 = {next3} e3
    @Override
    public void caseANext3E2(ANext3E2 node)
    {
        inANext3E2(node);
        node.getE3().apply(this);
        outANext3E2(node);
    }

    public void caseAAdditionE3(AAdditionE3 node)
    {
        inAAdditionE3(node);
        // e3 = {addition} e3 plus e4
        SaExp op1 = null;
        SaExp op2 = null;

        node.getE3().apply(this);
        op1 = (SaExp) this.returnValue;
        node.getE4().apply(this);
        op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpAdd(op1, op2);
        outAAdditionE3(node);
    }

    public void caseASoustractionE3(ASoustractionE3 node)
    {
        inASoustractionE3(node);
        // e3 = {soustraction} e3 moins e4
        SaExp op1 = null;
        SaExp op2 = null;

        node.getE3().apply(this);
        op1 = (SaExp) this.returnValue;
        node.getE4().apply(this);
        op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpSub(op1, op2);
        outASoustractionE3(node);
    }


    //e3 = {next4} e4
    @Override
    public void caseANext4E3(ANext4E3 node)
    {
        inANext4E3(node);
        node.getE4().apply(this);
        outANext4E3(node);
    }

    //e4 = {multiplication} e4 multiplier e5
    @Override
    public void caseAMultiplicationE4(AMultiplicationE4 node)
    {
        inAMultiplicationE4(node);
        SaExp op1 = null;
        SaExp op2 = null;
        node.getE4().apply(this);
        op1 = (SaExp) this.returnValue;
        node.getE5().apply(this);
        op2 = (SaExp) this.returnValue;

        this.returnValue = new SaExpMult(op1, op2);
        outAMultiplicationE4(node);
    }


    public void caseADivisionE4(ADivisionE4 node)
    {
        inADivisionE4(node);
        // e4 = {division} e4 diviser e5
        SaExp op1 = null;
        SaExp op2 = null;

        node.getE4().apply(this);
        op1 = (SaExp) this.returnValue;
        node.getE5().apply(this);
        op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpDiv(op1, op2);
        outADivisionE4(node);
    }

    public void caseANext5E4(ANext5E4 node)
    {
        inANext5E4(node);
        // e4  = {next5} e5
        node.getE5().apply(this);
        outANext5E4(node);
    }


    //e5 = {non} non e5
    @Override
    public void caseANonE5(ANonE5 node)
    {
        inANonE5(node);
        SaExp op1 = null;
        node.getNon().apply(this);
        op1 = (SaExp) this.returnValue;
        this.returnValue = new SaExpNot(op1);
        outANonE5(node);
    }

    public void caseANext6E5(ANext6E5 node)
    {
        inANext6E5(node);
        // e5  = {next} e6
        node.getE6().apply(this);
        outANext6E5(node);
    }

    @Override
    public void caseANombreE6(ANombreE6 node)
    {
        int entier = 0;
        inANombreE6(node);
        outANombreE6(node);
        entier = Integer.parseInt(node.getNombre().getText());
        this.returnValue = new SaExpInt(entier);
        outANombreE6(node);
    }

    @Override
    public void caseAFalseE6(AFalseE6 node)
    {
        inAFalseE6(node);
        node.getFaux().apply(this);
        this.returnValue = new SaExpFaux();
        outAFalseE6(node);
    }



}
