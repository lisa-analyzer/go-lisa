package it.unive.golisa.cfg.runtime.time.function;

import it.unive.golisa.cfg.expression.literal.GoTupleExpression;
import it.unive.golisa.cfg.runtime.time.type.Time;
import it.unive.golisa.cfg.type.GoStringType;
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
import it.unive.lisa.symbolic.value.BinaryExpression;
import it.unive.lisa.symbolic.value.Constant;
import it.unive.lisa.symbolic.value.Identifier;
import it.unive.lisa.symbolic.value.operator.binary.BinaryOperator;
import it.unive.lisa.type.ReferenceType;
import it.unive.lisa.type.Type;
import it.unive.lisa.type.TypeSystem;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;

/**
 * func Parse(layout, value string) (Time, error).
 * 
 * @author <a href="mailto:vincenzo.arceri@unipr.it">Vincenzo Arceri</a>
 */
public class Parse extends NativeCFG {

	/**
	 * Builds the native cfg.
	 * 
	 * @param location the location where this native cfg is defined
	 * @param timeUnit the unit to which this native cfg belongs to
	 */
	public Parse(CodeLocation location, CodeUnit timeUnit) {
		super(new CodeMemberDescriptor(location, timeUnit, false, "Parse",
				GoTupleType.lookup(new Parameter(location, "_", Time.getTimeType(timeUnit.getProgram())),
						new Parameter(location, "_", GoErrorType.INSTANCE)),
				new Parameter(location, "layout", GoStringType.INSTANCE),
				new Parameter(location, "value", GoStringType.INSTANCE)),
				ParseImpl.class);
	}

	/**
	 * The {@link Parse} implementation.
	 * 
	 * @author <a href="mailto:vincenzo.arceri@unipr.it">Vincenzo Arceri</a>
	 */
	public static class ParseImpl extends it.unive.lisa.program.cfg.statement.BinaryExpression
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
		public static ParseImpl build(CFG cfg, CodeLocation location, Expression... params) {
			return new ParseImpl(cfg, location, params[0], params[1]);
		}

		/**
		 * Builds the pluggable statement.
		 * 
		 * @param cfg      the {@link CFG} where this pluggable statement lies
		 * @param location the location where this pluggable statement is
		 *                     defined
		 * @param left     the left-hand side of this expression
		 * @param right    the right-hand side of this expression
		 */
		public ParseImpl(CFG cfg, CodeLocation location, Expression left, Expression right) {
			super(cfg, location, "ParseImpl", GoTupleType.lookup(new Parameter(location, "_", Time.getTimeType(null)),
					new Parameter(location, "_", GoErrorType.INSTANCE)), left, right);
		}

		@Override
		public <A extends AbstractLattice<A>, D extends AbstractDomain<A>> AnalysisState<A> fwdBinarySemantics(
				InterproceduralAnalysis<A, D> interprocedural, AnalysisState<A> state, SymbolicExpression left,
				SymbolicExpression right, StatementStore<A> expressions) throws SemanticException {

			Unit unit = getProgram().getUnit("time");
			Collection<CodeMember> members = unit.getCodeMembersByName("Parse");

			Annotations annots = new Annotations();
			for (CodeMember cm : members) {
				for (Annotation a : cm.getDescriptor().getAnnotations()) {
					annots.addAnnotation(a);
				}
			}
			
			if (original instanceof ResolvedCall)
				for (CodeMember target : ((ResolvedCall) original).getTargets())
					for (Annotation ann : target.getDescriptor().getAnnotations())
						annots.addAnnotation(ann);

			Type timeType = Time.getTimeType(getProgram());
			GoTupleType tupleType = GoTupleType.getTupleTypeOf(getLocation(),
					new ReferenceType(timeType), GoErrorType.INSTANCE);

			BinaryOperator binaryOperator = new ParseOperator(tupleType);

			AnalysisState<A> pState = interprocedural.getAnalysis().smallStepSemantics(state, new BinaryExpression(tupleType, left, right, binaryOperator, getLocation()), original);
			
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
	
	
		/**
		 * The parse operator returning the tuple expression result.
		 * 
		 * @author <a href="luca.olivieri@unive.it">Luca Olivieri</a>
		 */
		public static class ParseOperator implements BinaryOperator {
		
			private GoTupleType tupleType;
		
			// it should be unique, but for now create a tupleType require the location
			public ParseOperator(GoTupleType tupleType) {
				this.tupleType = tupleType;
			}
		
			@Override
			public String toString() {
				return "Parse_Operator";
			}
		
			@Override
			public Set<Type> typeInference(TypeSystem types, Set<Type> left, Set<Type> right) {
				return Collections.singleton(tupleType);
			}
			
			
		}
	}
}
