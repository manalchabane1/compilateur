package ts;
import sa.*;
import util.*;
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
        // si dans une fonction table locale courante sinon globale
        Ts tableCourante = (tableLocaleCourante != null) ? tableLocaleCourante : tableGlobale;
        String identif = node.getNom();
        Type type = node.getType();

        TsItemVar itemVar = tableCourante.getVar(identif);

        //Il n’y a pas deux variables identiques déclarées dans une même portée
        if (itemVar != null && itemVar.portee == tableCourante){
            throw new ErrorException(Error.TS, "la variable " + identif + "existe deja dans la table");
        }

        if (context == Context.PARAM){
            node.setTsItem(tableCourante.addParam(identif, type));
        } else {
            node.setTsItem(tableCourante.addVar(identif, type));
        }

        defaultOut(node);
        return null;
    }

    // DEC -> var id taille
    public Void visit(SaDecTab node) throws Exception{
        defaultIn(node);
        String identif = node.getNom();
        Type type = node.getType();
        int taille = node.getTaille();

        //Un tableau est toujours une variable globale
        if (tableLocaleCourante != null){
            throw new ErrorException(Error.TS, "Un tableau est toujours une variable globale " + identif);
        }

        //Il n’y a pas deux variables identiques déclarées dans une même portée
        if (tableGlobale.getVar(identif) != null){
            throw new ErrorException(Error.TS, "la variable " + identif + "existe deja dans la table");
        }

        node.setTsItem(tableGlobale.addTab(identif, type, taille));

        defaultOut(node);
        return null;
    }

    // DEC -> fct id LDEC LDEC LINST
    public Void visit(SaDecFonc node) throws Exception
    {
        defaultIn(node);
        String identif = node.getNom();

        // il n'y a pas deux fonctions identiques
        if (tableGlobale.getFct(identif) != null){
            throw new ErrorException(Error.TS, "la fonction " + identif + "existe deja dans la table");
        }

        // creation de la table locale de la fonction
        Ts tablelocale = new Ts();

        //Arguments formels
        int nbArgs = 0;
        SaLDecVar parametres = node.getParametres();
        while (parametres != null){
            if (parametres.getTete() != null) nbArgs++;
            parametres = parametres.getQueue();
        }

        //La fonction va dans la table globale avec sa table locale
        TsItemFct itemFct = tableGlobale.addFct(
                identif,
                node.getTypeRetour(),
                nbArgs,
                tablelocale,
                node
        );
        //lien AST -> TS
        node.tsItem = itemFct;

        tableLocaleCourante = tablelocale;

        //Visite des parametres, contexte = PARAM
        context = Context.PARAM;
        if (node.getParametres() != null) node.getParametres().accept(this);

        //visite des vars locales et corps de la fonct, contexte = LOCAL
        context = Context.LOCAL;
        if (node.getVariable() != null) node.getVariable().accept(this);
        if (node.getCorps() != null) node.getCorps().accept(this);

        //Retour au context GLOBAL
        tableLocaleCourante = null;
        context = Context.GLOBAL;

        defaultOut(node);
        return null;
    }

    public Void visit(SaVarSimple node) throws Exception
    {
        defaultIn(node);

        String identif = node.getNom();
        TsItemVar itemVar = null;

        //recherche locale puis globale
        if (tableLocaleCourante != null){
            itemVar = tableLocaleCourante.getVar(identif);
        }
        if (itemVar == null){
            itemVar = tableGlobale.getVar(identif);
        }

        // les variables doivent etre declaree
        if (itemVar == null){
            throw new ErrorException(Error.TS, "La variable " + identif + "est non declaree");
        }

        // Les tableaux sont pas des vars simples
        if (itemVar instanceof TsItemVarTab){
            throw new ErrorException(Error.TS, "Le tableau " + identif + "est utilise sans indice");
        }

        //lien AST -> TS
        node.tsItem = (TsItemVarSimple) itemVar;
        defaultOut(node);
        return null;
    }

    public Void visit(SaVarIndicee node) throws Exception
    {
        defaultIn(node);

        String identif = node.getNom();
        TsItemVar itemVar = null;

        //recherche locale puis globale
        if (tableLocaleCourante != null){
            itemVar = tableLocaleCourante.getVar(identif);
        }
        if (itemVar == null){
            itemVar = tableGlobale.getVar(identif);
        }

        // les variables doivent etre declaree
        if (itemVar == null){
            throw new ErrorException(Error.TS, "La variable " + identif + "est non declaree");
        }

        //Les vars simples peuvent pas etre indicee
        if (!(itemVar instanceof TsItemVarTab)){
            throw new ErrorException(Error.TS, "La variable " + identif + "est une variable simple (ne peut pas etre indicees)");
        }

        //lien AST -> TS
        node.tsItem = itemVar;

        node.getIndice().accept(this);
        defaultOut(node);
        return null;
    }

    public Void visit(SaAppel node) throws Exception
    {
        defaultIn(node);

        String identif = node.getNom();

        //Les fonctions doivent etre declarees
        TsItemFct itemFct = tableGlobale.getFct(identif);
        if (itemFct == null){
            throw new ErrorException(Error.TS, "La fonction " + identif + "est non declaree");
        }

        //visiter les arguments
        if(node.getArguments() != null) node.getArguments().accept(this);

        //Le nombre d'arguments reels = normbre d'arguments formels
        int nbReels = 0;
        SaLExp lExp = node.getArguments();
        while (lExp != null){
            if (lExp.getTete() != null) nbReels++;
            lExp = lExp.getQueue();
        }

        if (nbReels != itemFct.nbArgs){
            throw new ErrorException(Error.TS, "Le nombre d'arguments est incorrecte pour " + identif + "(attendu " + itemFct.nbArgs + ", obtenu " + nbReels + ")");
        }

        //lien AST -> TS
        node.tsItem = itemFct;

        defaultOut(node);
        return null;
    }

}
