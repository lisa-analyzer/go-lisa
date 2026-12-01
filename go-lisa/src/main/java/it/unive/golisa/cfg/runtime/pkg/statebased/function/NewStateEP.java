package it.unive.golisa.cfg.runtime.pkg.statebased.function;

import it.unive.golisa.cfg.expression.literal.GoTupleExpression;
import it.unive.golisa.cfg.runtime.pkg.statebased.type.KeyEndorsementPolicy;
import it.unive.golisa.cfg.type.composite.GoErrorType;
import it.unive.golisa.cfg.type.composite.GoTupleType;
import it.unive.lisa.analysis.AbstractDomain;
import it.unive.lisa.analysis.AbstractLattice;
import it.unive.lisa.analysis.AnalysisState;
import it.unive.lisa.analysis.SemanticException;
import it.unive.lisa.analysis.StatementStore;
import it.unive.lisa.interprocedural.InterproceduralAnalysis;
import it.unive.lisa.program.CodeUnit;
import it.unive.lisa.program.Unit;
import it.unive.lisa.program.annotations.Annotation;
import it.unive.lisa.program.annotations.Annotations;
import it.unive.lisa.program.cfg.CFG;
import it.unive.lisa.program.cfg.CodeLocation;
import it.unive.lisa.program.cfg.CodeMember;
import it.unive.lisa.program.cfg.CodeMemberDescriptor;
import it.unive.lisa.program.cfg.NativeCFG;
import it.unive.lisa.program.cfg.Parameter;
import it.unive.lisa.program.cfg.statement.Expression;
import it.unive.lisa.program.cfg.statement.PluggableStatement;
import it.unive.lisa.program.cfg.statement.Statement;
import it.unive.lisa.program.cfg.statement.call.ResolvedCall;
import it.unive.lisa.symbolic.SymbolicExpression;
import it.unive.lisa.symbolic.value.Constant;
import it.unive.lisa.symbolic.value.Identifier;
import it.unive.lisa.type.Type;
import java.util.Collection;

/**
 * func NewStateEP(policy []byte) (KeyEndorsementPolicy, error).
 * 
 * @author <a href="mailto:luca.olivieri@univr.it">Luca Olivieri</a>
 */
public class NewStateEP extends NativeCFG {

	/**
	 * Builds the native cfg.
	 * 
	 * @param location          the location where this native cfg is defined
	 * @param statebasedPackage the unit to which this native cfg belongs to
	 */
	public NewStateEP(CodeLocation location, CodeUnit statebasedPackage) {
		super(new CodeMemberDescriptor(location, statebasedPackage, false, "NewStateEP",
				GoTupleType.getTupleTypeOf(location,
						KeyEndorsementPolicy.getKeyEndorsementPolicyType(statebasedPackage.getProgram()),
						GoErrorType.INSTANCE),
				new Parameter(location, "policy", KeyEndorsementPolicy.getKeyEndorsementPolicyType(null))),
				NewStateEPImpl.class);
	}

	/**
	 * The NewStateEP implementation.
	 * 
	 * @author <a href="mailto:vincenzo.arceri@unipr.it">Vincenzo Arceri</a>
	 */
	public static class NewStateEPImpl extends it.unive.lisa.program.cfg.statement.UnaryExpression
			implements PluggableStatement {

		private Statement original;

		@Override
		public void setOriginatingStatement(Statement st) {
			original = st;
		}

		@Override
		protected int compareSameClassAndParams(Statement o) {
			return 0; // nothing else to compare
		}

		/**
		 * Builds the pluggable statement.
		 * 
		 * @param cfg      the {@link CFG} where this pluggable statement lies
		 * @param location the location where this pluggable statement is
		 *                     defined
		 * @param params   the parameters
		 * 
		 * @return the pluggable statement
		 */
		public static NewStateEPImpl build(CFG cfg, CodeLocation location, Expression... params) {
			return new NewStateEPImpl(cfg, location, params[0]);
		}

		/**
		 * Builds the pluggable statement.
		 * 
		 * @param cfg      the {@link CFG} where this pluggable statement lies
		 * @param location the location where this pluggable statement is
		 *                     defined
		 * @param expr     the expression
		 */
		public NewStateEPImpl(CFG cfg, CodeLocation location, Expression expr) {
			super(cfg, location, "NewStateEPImpl",
					GoTupleType.getTupleTypeOf(location, KeyEndorsementPolicy.getKeyEndorsementPolicyType(null),
							GoErrorType.INSTANCE),
					expr);
		}

		@Override
		public <A extends AbstractLattice<A>, D extends AbstractDomain<A>> AnalysisState<A> fwdUnarySemantics(
				InterproceduralAnalysis<A, D> interprocedural, AnalysisState<A> state, SymbolicExpression expr,
				StatementStore<A> expressions) throws SemanticException {

			Type kepType = KeyEndorsementPolicy.getKeyEndorsementPolicyType(getProgram());

			GoTupleType tupleType = GoTupleType.getTupleTypeOf(original.getLocation(), kepType, GoErrorType.INSTANCE);

			Annotations annots = new Annotations();
			
			Unit unit = getProgram().getUnit("statebased");
			Collection<CodeMember> members = unit.getCodeMembersByName("NewStateEP");

			for (CodeMember cm : members) {
				for (Annotation a : cm.getDescriptor().getAnnotations()) {
					annots.addAnnotation(a);
				}
			}
			
			if (original instanceof ResolvedCall)
				for (CodeMember target : ((ResolvedCall) original).getTargets())
					for (Annotation ann : target.getDescriptor().getAnnotations())
						annots.addAnnotation(ann);
			
			
			AnalysisState<A> pState = interprocedural.getAnalysis().smallStepSemantics(state, expr, original);
			
			AnalysisState<A> ret = state.bottom();
			
			for(SymbolicExpression exp : interprocedural.getAnalysis().rewrite(state, state.getExecutionExpressions(), original)) {
				if(exp instanceof Identifier) {
					Identifier v = (Identifier) exp;
					for (Annotation ann : annots)
						v.addAnnotation(ann);
				}
				
				ret = ret.lub(GoTupleExpression.allocateTupleExpression(interprocedural, pState,
					annots, 
					this,
					getLocation(), 
					tupleType,
					exp,
					new Constant(GoErrorType.INSTANCE, "error", getLocation())));
			}			
			return ret;
		}

	}
}
