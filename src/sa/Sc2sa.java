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
        // on visite e5 et pas le non
        node.getE5().apply(this);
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

   public void caseAParenthesesE6(AParenthesesE6 node)
    {
        inAParenthesesE6(node);
        // e6 = {parentheses} po e pf
        if(node.getE() != null) {
            node.getE().apply(this);
        }
        outAParenthesesE6(node);
    }

    public void caseAVariableE6(AVariableE6 node)
    {
        // {variable} var
        inAVariableE6(node);
        node.getVar().apply(this);
        this.returnValue = new SaExpVar((SaVar) this.returnValue);
        outAVariableE6(node);
    }


    public void caseANombreE6(ANombreE6 node)
    {
        // {nombre} nombre
        int entier = 0;
        inANombreE6(node);
        entier = Integer.parseInt(node.getNombre().getText());
        this.returnValue = new SaExpInt(entier);
        outANombreE6(node);
    }

    public void caseATrueE6(ATrueE6 node)
    {
        // {true} vrai
        inATrueE6(node);
        node.getVrai().apply(this);
        this.returnValue = new SaExpVrai();
        outATrueE6(node);
    }

    @Override
    public void caseAFalseE6(AFalseE6 node)
    {
        // {false} faux
        inAFalseE6(node);
        node.getFaux().apply(this);
        this.returnValue = new SaExpFaux();
        outAFalseE6(node);
    }

    public void caseAFonctionE6(AFonctionE6 node)
    {
        inAFonctionE6(node);
        // {fonction} af
        node.getAf().apply(this);
        SaAppel appel = (SaAppel) this.returnValue;

        this.returnValue = new SaExpAppel(appel);
        outAFonctionE6(node);
    }

    public void caseALireE6(ALireE6 node)
    {
        inALireE6(node);
        this.returnValue = new SaExpLire();
        outALireE6(node);
    }

    public void caseAIdentifiantVar(AIdentifiantVar node)
    {
        // var = {identifiant} identif
        inAIdentifiantVar(node);
        // pour l'identifiant, on fait get.text
        String nom = node.getIdentif().getText();
        this.returnValue = new SaVarSimple(nom);
        outAIdentifiantVar(node);
    }

    public void caseATableauVar(ATableauVar node)
    {
        inATableauVar(node);
        // {tableau} identif ao e ac
        String nom = node.getIdentif().getText();
        node.getE().apply(this);
        SaExp indice = (SaExp) this.returnValue;

        this.returnValue = new SaVarIndicee(nom, indice);
        outATableauVar(node);
    }

    public void caseAAffectationI(AAffectationI node)
    {
        inAAffectationI(node);
        // i = {affectation} var egale e point_virgule
        // le var
        node.getVar().apply(this);
        SaVar var = (SaVar) this.returnValue;

        // le e
        node.getE().apply(this);
        SaExp exp = (SaExp) this.returnValue;

        // le résultat final
        this.returnValue = new SaInstAffect(var, exp);
        outAAffectationI(node);
    }

    public void caseAConditionI(AConditionI node)
    {
        inAConditionI(node);
        // {condition} si e alors bi sinonbi
        node.getE().apply(this);
        SaExp exp = (SaExp) this.returnValue;

        // alors
        node.getBi().apply(this);
        SaInst alorsBloc = (SaInst) this.returnValue;

        // sinon
        node.getSinonbi().apply(this);
        SaInst sinonBloc = (SaInst) this.returnValue;

        this.returnValue = new SaInstSi(exp, alorsBloc, sinonBloc);
        outAConditionI(node);
    }

    public void caseADowhileI(ADowhileI node)
    {
        inADowhileI(node);
        // {dowhile} tantque e faire bi
        node.getE().apply(this);
        SaExp exp = (SaExp) this.returnValue;

        // faire
        node.getBi().apply(this);
        SaInst bloc = (SaInst) this.returnValue;

        this.returnValue = new SaInstTantQue(exp, bloc);
        outADowhileI(node);
    }

    public void caseAReturnI(AReturnI node)
    {
        inAReturnI(node);
        // {return} retour e point_virgule
        node.getE().apply(this);
        SaExp exp = (SaExp) this.returnValue;

        // le return
        this.returnValue = new SaInstRetour(exp);
        outAReturnI(node);
    }

    public void caseAEcrireI(AEcrireI node)
    {
        inAEcrireI(node);
        // {ecrire} ecrire po e pf point_virgule
        node.getE().apply(this);
        SaExp exp = (SaExp) this.returnValue;

        // le ecrire
        this.returnValue = new SaInstEcriture(exp);
        outAEcrireI(node);
    }

    public void caseABlocinstructionsBi(ABlocinstructionsBi node)
    {
        inABlocinstructionsBi(node);
        // bi = {blocinstructions} bo li bc
        SaLInst l = null;
        if(node.getLi() != null) {
            node.getLi().apply(this);
            l = (SaLInst) this.returnValue;
        }
        this.returnValue = new SaInstBloc(l);

        outABlocinstructionsBi(node);
    }

    public void caseAListeLi(AListeLi node)
    {
        inAListeLi(node);
        // li = {liste} i li
        node.getI().apply(this);
        SaInst tete = (SaInst) this.returnValue;

        node.getLi().apply(this);
        SaLInst queue = (SaLInst) this.returnValue;

        this.returnValue = new SaLInst(tete, queue);
        outAListeLi(node);
    }

    public void caseAVideLi(AVideLi node)
    {
        inAVideLi(node);
        this.returnValue = null;
        outAVideLi(node);
    }

    public void caseAWithelseSinonbi(AWithelseSinonbi node)
    {
        inAWithelseSinonbi(node);
        // sinonbi= {withelse} sinon bi
        node.getBi().apply(this);
        this.returnValue = new SaInstBloc((SaLInst) this.returnValue);

        outAWithelseSinonbi(node);
    }

    public void caseAWithoutelseSinonbi(AWithoutelseSinonbi node)
    {
        inAWithoutelseSinonbi(node);
        this.returnValue = null;
        outAWithoutelseSinonbi(node);
    }

    public void caseADeffonctionAf(ADeffonctionAf node)
    {
        inADeffonctionAf(node);
        // af = {deffonction} identif po le pf
        // Appel a une fonction
        // identif
        String nom = node.getIdentif().getText();

        // liste d'expressions
        node.getLe().apply(this);
        SaLExp arguments = (SaLExp) this.returnValue;

        this.returnValue = new SaAppel(nom, arguments);
        outADeffonctionAf(node);
    }

    public void caseAListeexpressionLe(AListeexpressionLe node)
    {
        inAListeexpressionLe(node);
        // le = {listeexpression} e lee
        node.getE().apply(this);
        SaExp exp = (SaExp) this.returnValue;

        node.getLee().apply(this);
        SaLExp queue = (SaLExp) this.returnValue;

        this.returnValue = new SaLExp(exp, queue);
        outAListeexpressionLe(node);
    }

    public void caseAVide1Le(AVide1Le node)
    {
        inAVide1Le(node);
        this.returnValue = null;
        outAVide1Le(node);
    }

    public void caseAListeLee(AListeLee node)
    {
        inAListeLee(node);
        // lee = {liste} virgule e lee
        node.getE().apply(this);
        SaExp exp = (SaExp) this.returnValue;

        node.getLee().apply(this);
        SaLExp queue = (SaLExp) this.returnValue;

        this.returnValue = new SaLExp(exp, queue);
        outAListeLee(node);
    }

    public void caseAVide2Lee(AVide2Lee node)
    {
        inAVide2Lee(node);
        this.returnValue = null;
        outAVide2Lee(node);
    }

    public void caseADeclvarDv(ADeclvarDv node)
    {
        inADeclvarDv(node);
        // dv = {declvar} entier identif
        String nom = node.getIdentif().getText();
        this.returnValue = new SaDecVarSimple(nom, Type.ENTIER);
        outADeclvarDv(node);
    }

    public void caseADeclvar2Dv(ADeclvar2Dv node)
    {
        inADeclvar2Dv(node);
        // dv = {declvar2} bool identif
        String nom = node.getIdentif().getText();
        this.returnValue = new SaDecVarSimple(nom, Type.BOOL);
        outADeclvar2Dv(node);
    }

    public void caseATab1Dv(ATab1Dv node)
    {
        inATab1Dv(node);
        // {tab1} entier identif ao nombre ac
        String nom = node.getIdentif().getText();
        int taille = Integer.parseInt(node.getNombre().getText());

        this.returnValue = new SaDecTab(nom, Type.ENTIER, taille);
        outATab1Dv(node);
    }

    public void caseATab2Dv(ATab2Dv node)
    {
        inATab2Dv(node);
        // dv = {tab2} bool identif ao nombre ac
        String nom = node.getIdentif().getText();
        int taille = Integer.parseInt(node.getNombre().getText());

        this.returnValue = new SaDecTab(nom, Type.BOOL, taille);
        outATab2Dv(node);
    }

    public void caseAListedeclvarLdv(AListedeclvarLdv node)
    {
        inAListedeclvarLdv(node);
        // ldv = {listedeclvar} dv ldve
        node.getDv().apply(this);
        SaDecVar tete = (SaDecVar) this.returnValue;

        node.getLdve().apply(this);
        SaLDecVar queue = (SaLDecVar) this.returnValue;

        this.returnValue = new SaLDecVar(tete, queue);
        outAListedeclvarLdv(node);
    }

    public void caseAVide3Ldv(AVide3Ldv node)
    {
        inAVide3Ldv(node);
        this.returnValue = null;
        outAVide3Ldv(node);
    }

    public void caseAListedeclvar2Ldve(AListedeclvar2Ldve node)
    {
        inAListedeclvar2Ldve(node);
        // ldve = {listedeclvar2} virgule dv ldve
        node.getDv().apply(this);
        SaDecVar tete = (SaDecVar) this.returnValue;

        node.getLdve().apply(this);
        SaLDecVar queue = (SaLDecVar) this.returnValue;

        this.returnValue = new SaLDecVar(tete, queue);
        outAListedeclvar2Ldve(node);
    }

    public void caseAVide4Ldve(AVide4Ldve node)
    {
        inAVide4Ldve(node);
        this.returnValue = null;
        outAVide4Ldve(node);
    }

    public void caseADeclfctDf(ADeclfctDf node)
    {
        inADeclfctDf(node);
        // df = {declfct} opttype identif po ldv pf localldv bi
        // type retour
        node.getOpttype().apply(this);
        Type typeRetour = this.returnType;

        // identif
        String nom = node.getIdentif().getText();

        // parametres
        node.getLdv().apply(this);
        SaLDecVar params = (SaLDecVar) this.returnValue;

        // listes de variables locales
        node.getLocalldv().apply(this);
        SaLDecVar varsLocales = (SaLDecVar) this.returnValue;

        // le bloc d'instructions
        node.getBi().apply(this);
        SaInst bi = (SaInst) this.returnValue;

        this.returnValue = new SaDecFonc(nom, typeRetour, params, varsLocales, bi);

        outADeclfctDf(node);
    }

    public void caseAListedeclvarrLocalldv(AListedeclvarrLocalldv node)
    {
        inAListedeclvarrLocalldv(node);
        // localldv = {listedeclvarr} dv ldve
        node.getDv().apply(this);
        SaDecVar tete = (SaDecVar) this.returnValue;

        node.getLdve().apply(this);
        SaLDecVar queue = (SaLDecVar) this.returnValue;

        this.returnValue = new SaLDecVar(tete, queue);
        outAListedeclvarrLocalldv(node);
    }

    public void caseAVide3Localldv(AVide3Localldv node)
    {
        inAVide3Localldv(node);
        this.returnValue = null;
        outAVide3Localldv(node);
    }

    public void caseAOpttypeentierOpttype(AOpttypeentierOpttype node)
    {
        inAOpttypeentierOpttype(node);
        // opttype = {opttypeentier} entier
        this.returnType = Type.ENTIER;
        outAOpttypeentierOpttype(node);
    }

    public void caseAOpttypeboolOpttype(AOpttypeboolOpttype node)
    {
        inAOpttypeboolOpttype(node);
        // opttype = {opttypebool} bool
        this.returnType = Type.BOOL;
        outAOpttypeboolOpttype(node);
    }

    public void caseAVide5Opttype(AVide5Opttype node)
    {
        inAVide5Opttype(node);
        this.returnType = Type.NUL;
        outAVide5Opttype(node);
    }

    public void caseAListfctLdf(AListfctLdf node)
    {
        inAListfctLdf(node);
        // ldf = {listfct} df ldf
        node.getDf().apply(this);
        SaDecFonc tete = (SaDecFonc) this.returnValue;

        node.getLdf().apply(this);
        SaLDecFonc queue = (SaLDecFonc) this.returnValue;

        this.returnValue = new SaLDecFonc(tete, queue);
        outAListfctLdf(node);
    }

    public void caseAVide6Ldf(AVide6Ldf node)
    {
        inAVide6Ldf(node);
        this.returnValue = null;
        outAVide6Ldf(node);
    }

    public void caseAProgProg(AProgProg node)
    {
        inAProgProg(node);
        // prog =  {prog} ldv ldf
        node.getLdv().apply(this);
        SaLDecVar vars = (SaLDecVar) this.returnValue;

        node.getLdf().apply(this);
        SaLDecFonc foncs = (SaLDecFonc) this.returnValue;

        SaProg prog = new SaProg(vars, foncs);

        this.saRoot = prog;
        this.returnValue = prog;

        outAProgProg(node);
    }
}
