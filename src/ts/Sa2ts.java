package ts;
import sa.*;
import util.Error;

public class Sa2ts extends SaDepthFirstVisitor <Void> {
    enum Context {
	LOCAL,
	GLOBAL,
	PARAM
    }
    
    private Ts tableGlobale;
    private Ts tableLocaleCourante;
    private Context context;
    
    public Ts getTableGlobale(){return this.tableGlobale;}

    public Sa2ts()
    {
	tableGlobale = new Ts();
	tableLocaleCourante = null;
	context = Context.GLOBAL;
    }

    public void defaultIn(SaNode node)
    {
	//	System.out.println("<" + node.getClass().getSimpleName() + ">");
    }

    public void defaultOut(SaNode node)
    {
	//	System.out.println("</" + node.getClass().getSimpleName() + ">");
    }


    // DEC -> var id
    public Void visit(SaDecVar node) throws Exception
    {
        defaultIn(node);
        String identif = node.getNom();
        Ts tableCourante = null;
        if (context == Context.GLOBAL){
            tableCourante = tableGlobale;
        } else if (context == Context.LOCAL) {
            tableCourante = tableLocaleCourante;
        }
        if tableCourante.getVar(identif) != null{
            //renvoyer une exception
    }

        tableLocaleCourante.addVar(identif, type);

        tableGlobale.addVar(identif, type);



        else{

        }
        defaultOut(node);
        return null;
    }

}
