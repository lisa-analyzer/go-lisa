package it.unive.golisa.cfg.expression.binary;

import it.unive.golisa.cfg.type.GoStringType;
import it.unive.lisa.analysis.AbstractDomain;
import it.unive.lisa.analysis.AbstractLattice;
import it.unive.lisa.analysis.AnalysisState;
import it.unive.lisa.analysis.SemanticException;
import it.unive.lisa.analysis.StatementStore;
import it.unive.lisa.interprocedural.InterproceduralAnalysis;
import it.unive.lisa.program.SourceCodeLocation;
import it.unive.lisa.program.cfg.CFG;
import it.unive.lisa.program.cfg.statement.Expression;
import it.unive.lisa.program.cfg.statement.Statement;
import it.unive.lisa.symbolic.SymbolicExpression;
import it.unive.lisa.symbolic.value.BinaryExpression;
import it.unive.lisa.symbolic.value.operator.binary.BinaryOperator;
import it.unive.lisa.symbolic.value.operator.binary.NumericNonOverflowingAdd;
import it.unive.lisa.symbolic.value.operator.binary.StringConcat;
import it.unive.lisa.type.Type;
import it.unive.lisa.type.Untyped;

import java.util.Set;

/**
 * A Go numerical sum expression (e.g., x + y).
 * 
 * @author <a href="mailto:vincenzo.arceri@unipr.it">Vincenzo Arceri</a>
 */
public class GoSum extends it.unive.lisa.program.cfg.statement.BinaryExpression implements GoBinaryNumericalOperation {

	/**
	 * Builds the sum expression.
	 *
	 * @param cfg      the {@link CFG} where this expression lies
	 * @param location the location where this expression is defined
	 * @param left     the left-hand side of this expression
	 * @param right    the right-hand side of this expression
	 */
	public GoSum(CFG cfg, SourceCodeLocation location, Expression left, Expression right) {
		super(cfg, location, "+", left, right);
	}

	@Override
	protected int compareSameClassAndParams(Statement o) {
		return 0; // nothing else to compare
	}

	@Override
	public <A extends AbstractLattice<A>, D extends AbstractDomain<A>> AnalysisState<A> fwdBinarySemantics(
			InterproceduralAnalysis<A, D> interprocedural, AnalysisState<A> state, SymbolicExpression left,
			SymbolicExpression right, StatementStore<A> expressions) throws SemanticException {
		BinaryOperator op = NumericNonOverflowingAdd.INSTANCE;
		Type type = Untyped.INSTANCE;
		AnalysisState<A> result = state.bottom();

		if (left.getStaticType().isNumericType() && right.getStaticType().isNumericType()) {
			op = NumericNonOverflowingAdd.INSTANCE;
			type = resultType(left.getStaticType(), right.getStaticType());
			result = interprocedural.getAnalysis().smallStepSemantics(state,
					new BinaryExpression(type, left, right, op, getLocation()), this);
		} else if (left.getStaticType().isStringType() && right.getStaticType().isStringType()) {
			op = StringConcat.INSTANCE;
			type = GoStringType.INSTANCE;
			result = interprocedural.getAnalysis().smallStepSemantics(state,
					new BinaryExpression(type, left, right, op, getLocation()), this);
		} else {
			Set<Type> ltypes = interprocedural.getAnalysis().getRuntimeTypesOf(state, left, this);
			Set<Type> rtypes = interprocedural.getAnalysis().getRuntimeTypesOf(state, right, this);
			
			boolean isStringType = false;
			boolean isNumericType = false;
			Type leftNumericalType = Untyped.INSTANCE;
			Type rightNumericalType = Untyped.INSTANCE;
			for (Type leftType : ltypes) {
				if (leftType.isStringType()) {
					isStringType = true;
					break;
				} else if(leftType.isNumericType()) {
					isNumericType = true;
					leftNumericalType = leftType;
				}
			}
			
			if(!isStringType)
				for(Type rightType : rtypes) {
					if (rightType.isStringType()) {
						isStringType = true;
						break;
					} else if(rightType.isNumericType()) {
						isNumericType = true;
						rightNumericalType = rightType;
					}
			}
			
			if (isStringType) {
				op = StringConcat.INSTANCE;
				type = GoStringType.INSTANCE;
			} else if (isNumericType) {
				type = resultType(leftNumericalType, rightNumericalType);
			}
			
			result = result.lub(interprocedural.getAnalysis().smallStepSemantics(state,
					 new BinaryExpression(type, left, right, op, getLocation()), this));
		
		}
		return result;
	}

}