package it.unive.golisa.cfg.statement;

import it.unive.golisa.cfg.statement.block.BlockInfo;
import it.unive.golisa.cfg.statement.block.OpenBlock;
import it.unive.lisa.analysis.AbstractDomain;
import it.unive.lisa.analysis.AbstractLattice;
import it.unive.lisa.analysis.AnalysisState;
import it.unive.lisa.analysis.ScopeToken;
import it.unive.lisa.analysis.SemanticException;
import it.unive.lisa.analysis.StatementStore;
import it.unive.lisa.interprocedural.InterproceduralAnalysis;
import it.unive.lisa.program.cfg.CFG;
import it.unive.lisa.program.cfg.CodeLocation;
import it.unive.lisa.program.cfg.statement.VariableRef;
import it.unive.lisa.symbolic.SymbolicExpression;
import java.util.List;

/**
 * A reference to a variable that is aware of the chain of blocks between
 * where it is read and where it is declared. When the variable is declared
 * in an ancestor block (and not re-declared in any block in between), the
 * read is resolved against the scoped copy of the variable that the
 * corresponding {@link OpenBlock}s saved, instead of the (possibly missing)
 * bare identifier, so that the value tracked across block boundaries stays
 * consistent with what {@link it.unive.golisa.cfg.statement.block.CloseBlock}
 * will later restore.
 *
 * @author <a href="mailto:vincenzo.arceri@unipr.it">Vincenzo Arceri</a>
 */
public class GoVariableRef extends VariableRef {

	private final List<BlockInfo> blocksToDeclaration;

	private final OpenBlock containingBlock;

	/**
	 * Builds the variable reference.
	 *
	 * @param cfg             the cfg that this expression belongs to
	 * @param location        the location where this expression is defined
	 *                            within the source file
	 * @param name            the name of this variable
	 * @param listBlock       list of block information
	 * @param containingBlock the block containing this reference
	 */
	public GoVariableRef(CFG cfg, CodeLocation location, String name, List<BlockInfo> listBlock,
			OpenBlock containingBlock) {
		super(cfg, location, name);
		this.blocksToDeclaration = BlockInfo.getListOfBlocksBeforeDeclaration(listBlock, this);
		this.containingBlock = containingBlock;
	}

	@Override
	public <A extends AbstractLattice<A>, D extends AbstractDomain<A>> AnalysisState<A> forwardSemantics(
			AnalysisState<A> entryState, InterproceduralAnalysis<A, D> interprocedural, StatementStore<A> expressions)
			throws SemanticException {
		SymbolicExpression expr = getVariable();

		if (!blocksToDeclaration.isEmpty() && blocksToDeclaration.get(0).getOpen() == containingBlock) {
			// the variable is declared in an ancestor block: the real
			// OpenBlock statements already pushed these scopes onto the
			// whole state while reaching this point, so here we only need
			// to scope the identifier itself (not the state again) to
			// match the key that is actually present in entryState
			List<BlockInfo> blocksBeforeDecl = blocksToDeclaration.subList(0, blocksToDeclaration.size() - 1);
			for (int j = blocksBeforeDecl.size() - 1; j >= 0; j--)
				expr = expr.pushScope(new ScopeToken(blocksBeforeDecl.get(j).getOpen()), this);
		}

		return interprocedural.getAnalysis().smallStepSemantics(entryState, expr, this);
	}
}
