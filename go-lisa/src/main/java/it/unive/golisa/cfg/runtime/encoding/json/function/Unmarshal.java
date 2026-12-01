package it.unive.golisa.cfg.runtime.encoding.json.function;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import it.unive.golisa.cfg.type.GoNilType;
import it.unive.golisa.cfg.type.composite.GoErrorType;
import it.unive.golisa.cfg.type.composite.GoInterfaceType;
import it.unive.golisa.cfg.type.composite.GoSliceType;
import it.unive.golisa.cfg.type.numeric.unsigned.GoUInt8Type;
import it.unive.lisa.analysis.AbstractDomain;
import it.unive.lisa.analysis.AbstractLattice;
import it.unive.lisa.analysis.AnalysisState;
import it.unive.lisa.analysis.SemanticException;
import it.unive.lisa.analysis.StatementStore;
import it.unive.lisa.analysis.nonrelational.value.ValueEnvironment;
import it.unive.lisa.interprocedural.InterproceduralAnalysis;
import it.unive.lisa.lattices.SimpleAbstractState;
import it.unive.lisa.program.CodeUnit;
import it.unive.lisa.program.cfg.CFG;
import it.unive.lisa.program.cfg.CodeLocation;
import it.unive.lisa.program.cfg.CodeMemberDescriptor;
import it.unive.lisa.program.cfg.NativeCFG;
import it.unive.lisa.program.cfg.Parameter;
import it.unive.lisa.program.cfg.statement.BinaryExpression;
import it.unive.lisa.program.cfg.statement.Expression;
import it.unive.lisa.program.cfg.statement.PluggableStatement;
import it.unive.lisa.program.cfg.statement.Statement;
import it.unive.lisa.symbolic.SymbolicExpression;
import it.unive.lisa.symbolic.heap.HeapReference;
import it.unive.lisa.symbolic.value.Constant;
import it.unive.lisa.symbolic.value.Identifier;
import it.unive.lisa.symbolic.value.MemoryPointer;
import it.unive.lisa.symbolic.value.PushAny;
import it.unive.lisa.symbolic.value.Skip;
import it.unive.lisa.symbolic.value.operator.binary.BinaryOperator;
import it.unive.lisa.type.Type;
import it.unive.lisa.type.TypeSystem;

/**
 * func Unmarshal(data []byte, v interface{}) error.
 * 
 * @author <a href="mailto:luca.olivieri@univr.it">Luca Olivieri</a>
 */
public class Unmarshal extends NativeCFG {

	/**
	 * Builds the native cfg.
	 * 
	 * @param location the location where this native cfg is defined
	 * @param jsonUnit the unit to which this native cfg belongs to
	 */
	public Unmarshal(CodeLocation location, CodeUnit jsonUnit) {
		super(new CodeMemberDescriptor(location, jsonUnit, false, "Unmarshal", GoErrorType.INSTANCE,
				new Parameter(location, "data", GoSliceType.lookup(GoUInt8Type.INSTANCE)),
				new Parameter(location, "v", GoInterfaceType.getEmptyInterface())),
				UnmarshalImpl.class);
	}

	/**
	 * The {@link Unmarshal} implementation.
	 * 
	 * @author <a href="mailto:vincenzo.arceri@unipr.it">Vincenzo Arceri</a>
	 */
	public static class UnmarshalImpl extends BinaryExpression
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
		public static UnmarshalImpl build(CFG cfg, CodeLocation location, Expression... params) {
			return new UnmarshalImpl(cfg, location, params[0], params[1]);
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
		public UnmarshalImpl(CFG cfg, CodeLocation location, Expression left, Expression right) {
			super(cfg, location, "UnmarshalImpl", GoErrorType.INSTANCE, left, right);
		}

		@Override
		public <A extends AbstractLattice<A>, D extends AbstractDomain<A>> AnalysisState<A> fwdBinarySemantics(
				InterproceduralAnalysis<A, D> interprocedural, AnalysisState<A> state, SymbolicExpression left,
				SymbolicExpression right, StatementStore<A> expressions) throws SemanticException {

			
			 // cheap way to clone the state to avoid side effects
			 AnalysisState<A> ret = interprocedural.getAnalysis().smallStepSemantics(state, new Skip(getLocation()), original);
			
			if(left instanceof Identifier && (right instanceof Identifier || (right instanceof HeapReference && ((HeapReference) right).getExpression() instanceof Identifier))) {
				Identifier lhs = right instanceof HeapReference ? (Identifier) ((HeapReference) right).getExpression() : (Identifier) right;

				
				if (state.getExecutionState() instanceof SimpleAbstractState<?, ?, ?>) {
					SimpleAbstractState<?, ?, ?> simpleState = (SimpleAbstractState<?, ?, ?>) ret.getExecutionState();
					if (simpleState.valueState instanceof ValueEnvironment<?>) {
						
						ValueEnvironment<?> valueEnv = (ValueEnvironment<?>) simpleState.valueState;
						Map<Identifier, Object> map = new HashMap<>(valueEnv.getMap());
						map.put(lhs, map.get(left));
						
						for(SymbolicExpression exp : interprocedural.getAnalysis().reachableFrom(state, lhs, original)) {
							if(exp instanceof Identifier && !(exp instanceof MemoryPointer))
								map.put((Identifier)exp, map.get(left));
						}
						
						@SuppressWarnings({ "unchecked", "rawtypes" })
						ValueEnvironment rawValueEnv = valueEnv;
						rawValueEnv.function = map;
						
					}
				}
			}
			
			BinaryOperator operator = new BinaryOperator() {
				
				@Override
				public Set<Type> typeInference(TypeSystem types, Set<Type> left, Set<Type> right) {
					Set<Type> result = new HashSet<>();
					result.add(GoErrorType.INSTANCE);
					return result;
				}
			};
			
			return  interprocedural.getAnalysis()
					.smallStepSemantics(ret, new it.unive.lisa.symbolic.value.BinaryExpression(getStaticType(), left, right, operator, getLocation()), original);
			

		}
	}
}
