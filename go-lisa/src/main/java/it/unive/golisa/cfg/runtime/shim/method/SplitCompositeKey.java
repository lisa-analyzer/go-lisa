package it.unive.golisa.cfg.runtime.shim.method;

import it.unive.golisa.cfg.expression.literal.GoTupleExpression;
import it.unive.golisa.cfg.runtime.shim.type.ChaincodeStub;
import it.unive.golisa.cfg.type.GoStringType;
import it.unive.golisa.cfg.type.composite.GoErrorType;
import it.unive.golisa.cfg.type.composite.GoSliceType;
import it.unive.golisa.cfg.type.composite.GoTupleType;
import it.unive.lisa.analysis.AbstractDomain;
import it.unive.lisa.analysis.AbstractLattice;
import it.unive.lisa.analysis.AnalysisState;
import it.unive.lisa.analysis.SemanticException;
import it.unive.lisa.analysis.StatementStore;
import it.unive.lisa.interprocedural.InterproceduralAnalysis;
import it.unive.lisa.program.CompilationUnit;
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
import java.util.HashSet;
import java.util.Set;

/**
 * func (s *ChaincodeStub) SplitCompositeKey(compositeKey string) (string,
 * []string, error).
 * 
 * @author <a href="mailto:vincenzo.arceri@unipr.it">Vincenzo Arceri</a>
 */
public class SplitCompositeKey extends NativeCFG {
	/**
	 * Builds the native cfg.
	 * 
	 * @param location the location where this native cfg is defined
	 * @param shimUnit the unit to which this native cfg belongs to
	 */
	public SplitCompositeKey(CodeLocation location, CompilationUnit shimUnit) {
		super(new CodeMemberDescriptor(location, shimUnit, true, "SplitCompositeKey",
				GoTupleType.getTupleTypeOf(location, GoStringType.INSTANCE, GoSliceType.getSliceOfStrings(),
						GoErrorType.INSTANCE),
				new Parameter(location, "this", ChaincodeStub.getChaincodeStubType(shimUnit.getProgram())),
				new Parameter(location, "compositeKey", GoStringType.INSTANCE)),
				SplitCompositeKeyImpl.class);
	}

	/**
	 * The {@link SplitCompositeKey} implementation.
	 * 
	 * @author <a href="mailto:vincenzo.arceri@unipr.it">Vincenzo Arceri</a>
	 */
	public static class SplitCompositeKeyImpl extends it.unive.lisa.program.cfg.statement.BinaryExpression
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
		public static SplitCompositeKeyImpl build(CFG cfg, CodeLocation location, Expression... params) {
			return new SplitCompositeKeyImpl(cfg, location, params[0], params[1]);
		}

		/**
		 * Builds the pluggable statement.
		 * 
		 * @param cfg      the {@link CFG} where this pluggable statement lies
		 * @param location the location where this pluggable statement is
		 *                     defined
		 * @param left     the left expression
		 * @param right    the right expression
		 */
		public SplitCompositeKeyImpl(CFG cfg, CodeLocation location, Expression left, Expression right) {
			super(cfg, location, "SplitCompositeKeyImpl",
					GoTupleType.getTupleTypeOf(location, GoStringType.INSTANCE, GoSliceType.getSliceOfBytes(),
							GoErrorType.INSTANCE),
					left, right);
		}

		@Override
		public <A extends AbstractLattice<A>, D extends AbstractDomain<A>> AnalysisState<A> fwdBinarySemantics(
				InterproceduralAnalysis<A, D> interprocedural, AnalysisState<A> state, SymbolicExpression left,
				SymbolicExpression right, StatementStore<A> expressions) throws SemanticException {
			Type sliceOfStrings = GoSliceType.getSliceOfStrings();
			GoTupleType tupleType = GoTupleType.getTupleTypeOf(getLocation(),
					GoStringType.INSTANCE, new ReferenceType(sliceOfStrings), GoErrorType.INSTANCE);
	
			Unit unit = getProgram().getUnit("shim");
			Collection<CodeMember> members = unit.getCodeMembersByName("SplitCompositeKey");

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
			
			BinaryOperator operator = new BinaryOperator() {
				
				@Override
				public Set<Type> typeInference(TypeSystem types, Set<Type> left, Set<Type> right) {
					Set<Type> result = new HashSet<>();
					result.add(tupleType);
					return result;
				}
			};
			
			AnalysisState<A> pState = interprocedural.getAnalysis().smallStepSemantics(state, new BinaryExpression(getStaticType(), left, right, operator, getLocation()), original);
			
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
