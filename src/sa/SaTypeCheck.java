package sa;
import util.Type;
import util.Error;
import ts.*;

public class SaTypeCheck extends SaDepthFirstVisitor <Void>{
	private TsItemFct fonctionCourante;

	public SaTypeCheck(SaNode root)
	{
		try{
			root.accept(this);
		} catch(ErrorException e){
			System.err.print("ERREUR DE TYPAGE : ");
			System.err.println(e.getMessage());
			System.exit(e.getCode());
		} catch(Exception e){}
	}

	public void defaultIn(SaNode node)
	{
		//			System.out.println("<" + node.getClass().getSimpleName() + ">");
	}

	public void defaultOut(SaNode node)
	{
		//		System.out.println("</" + node.getClass().getSimpleName() + ">");
	}

	public Void visit(SaExpAdd node) throws Exception
	{
		defaultIn(node);
		node.getOp1().accept(this);
		node.getOp2().accept(this);
		if(!Type.checkCompatibility(node.getOp1().getType(), Type.ENTIER) ||
				!Type.checkCompatibility(node.getOp2().getType(),Type.ENTIER))
			throw new ErrorException(Error.TYPE, "exp addition");
		defaultOut(node);
		return null;
	}

	// EXP -> sub EXP EXP
	public Void visit(SaExpSub node) throws Exception
	{
		defaultIn(node);
		node.getOp1().accept(this);
		node.getOp2().accept(this);
		if(!Type.checkCompatibility(node.getOp1().getType(), Type.ENTIER) ||
				!Type.checkCompatibility(node.getOp2().getType(),Type.ENTIER))
			throw new ErrorException(Error.TYPE, "exp soustraction");
		defaultOut(node);
		return null;
	}

	// EXP -> mult EXP EXP
	public Void visit(SaExpMult node) throws Exception
	{
		defaultIn(node);
		node.getOp1().accept(this);
		node.getOp2().accept(this);
		if(!Type.checkCompatibility(node.getOp1().getType(), Type.ENTIER) ||
				!Type.checkCompatibility(node.getOp2().getType(),Type.ENTIER))
			throw new ErrorException(Error.TYPE, "exp multiplication");
		defaultOut(node);
		return null;
	}
	// EXP -> div EXP EXP
	public Void visit(SaExpDiv node) throws Exception {
		defaultIn(node);
		node.getOp1().accept(this);
		node.getOp2().accept(this);
		if(!Type.checkCompatibility(node.getOp1().getType(), Type.ENTIER) ||
				!Type.checkCompatibility(node.getOp2().getType(),Type.ENTIER))
			throw new ErrorException(Error.TYPE, "exp division");
		defaultOut(node);
		return null;
	}

	// EXP -> eq EXP EXP
	public Void visit(SaExpEqual node) throws Exception
	{
		defaultIn(node);
		node.getOp1().accept(this);
		node.getOp2().accept(this);
		if(!Type.checkCompatibility(node.getOp1().getType(),node.getOp2().getType()))
			throw new ErrorException(Error.TYPE, "exp égalité");
		defaultOut(node);
		return null;
	}
	// EXP -> inf EXP EXP
	public Void visit(SaExpInf node) throws Exception
	{
		defaultIn(node);
		node.getOp1().accept(this);
		node.getOp2().accept(this);
		if(!Type.checkCompatibility(node.getOp1().getType(), Type.ENTIER) ||
				!Type.checkCompatibility(node.getOp2().getType(),Type.ENTIER))
			throw new ErrorException(Error.TYPE, "exp inferiorite");
		defaultOut(node);
		return null;
	}

	// EXP -> and EXP EXP
	public Void visit(SaExpAnd node) throws Exception
	{
		defaultIn(node);
		node.getOp1().accept(this);
		node.getOp2().accept(this);
		if(!Type.checkCompatibility(node.getOp1().getType(), Type.BOOL) ||
				!Type.checkCompatibility(node.getOp2().getType(),Type.BOOL))
			throw new ErrorException(Error.TYPE, "exp AND");
		defaultOut(node);
		return null;
	}


	// EXP -> or EXP EXP
	public Void visit(SaExpOr node) throws Exception
	{
		defaultIn(node);
		node.getOp1().accept(this);
		node.getOp2().accept(this);
		if(!Type.checkCompatibility(node.getOp1().getType(), Type.BOOL) ||
				!Type.checkCompatibility(node.getOp2().getType(),Type.BOOL))
			throw new ErrorException(Error.TYPE, "exp OR");
		defaultOut(node);
		return null;
	}


	// EXP -> not EXP
	public Void visit(SaExpNot node) throws Exception
	{
		defaultIn(node);
		node.getOp1().accept(this);
		defaultOut(node);
		if(!Type.checkCompatibility(node.getOp1().getType(), Type.BOOL))
			throw new ErrorException(Error.TYPE, "exp NOT");
		return null;
	}



	public Void visit(SaInstAffect node) throws Exception
	{
		defaultIn(node);
		node.getLhs().accept(this);
		node.getRhs().accept(this);
		if(!Type.checkCompatibility(node.getRhs().getType(), node.getLhs().getTsItem().getType()))
			throw new ErrorException(Error.TYPE, "Affectation");
		defaultOut(node);
		return null;
	}



	public Void visit(SaInstSi node) throws Exception
	{
		defaultIn(node);
		node.getTest().accept(this);
		if(!Type.checkCompatibility(node.getTest().getType(), Type.BOOL))
			throw new ErrorException(Error.TYPE, "Condition Si");
		if (node.getAlors() != null)
			node.getAlors().accept(this);
		if(node.getSinon() != null) node.getSinon().accept(this);
		defaultOut(node);
		return null;
	}



	public Void visit(SaInstTantQue node) throws Exception
	{
		defaultIn(node);
		node.getTest().accept(this);
		if(!Type.checkCompatibility(node.getTest().getType(), Type.BOOL))
			throw new ErrorException(Error.TYPE, "Condition Tant que");
		if (node.getFaire() != null)
			node.getFaire().accept(this);
		defaultOut(node);
		return null;
	}

	//Retour ne voulais pas marcher sans celle la pour que les "retour" dans son corps sachent quel type de retour vérifier.
	public Void visit(SaDecFonc node) throws Exception
	{
		defaultIn(node);
		fonctionCourante = node.tsItem;

		if(node.getParametres() != null) node.getParametres().accept(this);
		if(node.getVariable() != null) node.getVariable().accept(this);
		if(node.getCorps() != null) node.getCorps().accept(this);

		defaultOut(node);
		return null;
	}

	// INST -> ret EXP
	public Void visit(SaInstRetour node) throws Exception {
		defaultIn(node);
		node.getVal().accept(this);
		if(!Type.checkCompatibility(node.getVal().getType(), fonctionCourante.getTypeRetour()))
			throw new ErrorException(Error.TYPE, "Type de retour");
		defaultOut(node);
		return null;
	}

	public Void visit(SaAppel node) throws Exception
	{
		defaultIn(node);
		if(node.getArguments() != null) node.getArguments().accept(this);

		SaLExp lArgs;
		SaLDecVar lParam;

		SaDecFonc decFonc = node.tsItem.saDecFonc;
		SaLDecVar param = decFonc.getParametres();

		for (lArgs = node.getArguments(), lParam = param;
			 lArgs != null && lParam != null;
			 lArgs = lArgs.getQueue(), lParam = lParam.getQueue())
		{
			if(!Type.checkCompatibility(lArgs.getTete().getType(), lParam.getTete().getType()))
				throw new ErrorException(Error.TYPE, "Appel fonction");
		}

		if(lArgs != null || lParam != null){
			throw new ErrorException(Error.TYPE, "Appel fonction");
		}

		defaultOut(node);
		return null;
	}

	public Void visit(SaVarIndicee node) throws Exception
	{
		defaultIn(node);
		node.getIndice().accept(this);
		if(!Type.checkCompatibility(node.getIndice().getType(), Type.ENTIER))
			throw new ErrorException(Error.TYPE, "indice de tableau");
		defaultOut(node);
		return null;
	}
}