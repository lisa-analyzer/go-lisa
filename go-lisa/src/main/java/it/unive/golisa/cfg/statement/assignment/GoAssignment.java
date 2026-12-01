package it.unive.golisa.cfg.statement.assignment;

import it.unive.golisa.cfg.statement.block.BlockInfo;
import it.unive.golisa.frontend.GoSyntaxException;
import it.unive.lisa.analysis.AbstractDomain;
import it.unive.lisa.analysis.AbstractLattice;
import it.unive.lisa.analysis.AnalysisState;
import it.unive.lisa.analysis.SemanticException;
import it.unive.lisa.analysis.StatementStore;
import it.unive.lisa.interprocedural.InterproceduralAnalysis;
import it.unive.lisa.program.cfg.CFG;
import it.unive.lisa.program.cfg.CodeLocation;
import it.unive.lisa.program.cfg.statement.BinaryExpression;
import it.unive.lisa.program.cfg.statement.Expression;
import it.unive.lisa.program.cfg.statement.Statement;
import it.unive.lisa.symbolic.SymbolicExpression;
import java.util.List;

/**
 * A Go assignment.
 * 
 * @author <a href="mailto:vincenzo.arceri@unipr.it">Vincenzo Arceri</a>
 */
public class GoAssignment extends BinaryExpression {

	/**
	 * The chain of blocks (starting from the block containing this assignment)
	 * to the block defining the assigned variable.
	 */
	private final List<BlockInfo> blocksToDeclaration;

	/**
	 * Builds the assignment, assigning {@code expression} to {@code target},
	 * happening at the given location in the program.
	 *
	 * @param cfg        the cfg that this statement belongs to
	 * @param location   the location where this statement is defined within
	 *                       the source file
	 * @param target     the target of the assignment
	 * @param expression the expression to assign to {@code target}
	 * @param listBlock  list of block information
	 */
	public GoAssignment(CFG cfg, CodeLocation location, Expression target, Expression expression,
			List<BlockInfo> listBlock) {
		super(cfg, location, "=", target, expression);
		this.blocksToDeclaration = BlockInfo.getListOfBlocksBeforeDeclaration(listBlock, getLeft());
	}

	@Override
	protected int compareSameClassAndParams(Statement o) {
		return 0; // nothing else to compare
	}

	@Override
	public final String toString() {
		return getLeft() + " = " + getRight();
	}

	@Override
	public <A extends AbstractLattice<A>, D extends AbstractDomain<A>> AnalysisState<A> fwdBinarySemantics(
			InterproceduralAnalysis<A, D> interprocedural, AnalysisState<A> state, SymbolicExpression left,
			SymbolicExpression right, StatementStore<A> expressions) throws SemanticException {
		// TODO: this check should be moved in the front-end
		if (!blocksToDeclaration.isEmpty()
				&& blocksToDeclaration.get(blocksToDeclaration.size() - 1).isConstantDeclaration(getLeft()))
			throw new GoSyntaxException("Cannot assign a value to '" + getLeft() + "' at " + getLeft().getLocation()
					+ ", because it is declared as 'const'");

		// left is already scoped by GoVariableRef when it refers to a
		// variable declared in an ancestor block, matching the keys that the
		// real OpenBlock statements already pushed onto state
		AnalysisState<A> result = interprocedural.getAnalysis().assign(state, left, right, this);

		if (!getRight().getMetaVariables().isEmpty())
			result = result.withExecution(result.getExecution().forgetIdentifiers(getRight().getMetaVariables(), this));
		if (!getLeft().getMetaVariables().isEmpty())
			result = result.withExecution(result.getExecution().forgetIdentifiers(getLeft().getMetaVariables(), this));

		return result;
	}
}