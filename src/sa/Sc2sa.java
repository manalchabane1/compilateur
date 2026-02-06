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


    //e1 = {next2} e2
    @Override
    public void caseANext1E(ANext1E node)
    {
        node.getE1().apply(this);
    }




}
