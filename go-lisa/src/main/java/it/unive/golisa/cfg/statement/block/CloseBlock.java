package it.unive.golisa.cfg.statement.block;

import java.util.HashSet;
import java.util.Set;

import it.unive.lisa.analysis.AbstractDomain;
import it.unive.lisa.analysis.AbstractLattice;
import it.unive.lisa.analysis.AnalysisState;
import it.unive.lisa.analysis.Lattice;
import it.unive.lisa.analysis.ScopeToken;
import it.unive.lisa.analysis.SemanticException;
import it.unive.lisa.analysis.StatementStore;
import it.unive.lisa.interprocedural.InterproceduralAnalysis;
import it.unive.lisa.lattices.ExpressionSet;
import it.unive.lisa.program.cfg.CFG;
import it.unive.lisa.program.cfg.CodeLocation;
import it.unive.lisa.program.cfg.edge.Edge;
import it.unive.lisa.program.cfg.statement.Statement;
import it.unive.lisa.program.cfg.statement.VariableRef;
import it.unive.lisa.symbolic.SymbolicExpression;
import it.unive.lisa.util.datastructures.graph.GraphVisitor;

/**
 * A close block statement.
 * 
 * @author <a href="mailto:vincenzo.arceri@unipr.it">Vincenzo Arceri</a>
 */
public class CloseBlock extends Statement {

	private OpenBlock open;
	
	private Set<VariableRef> redeclareds;

	/**
	 * Builds the close of a code block.
	 * 
	 * @param cfg      the cfg that this statement belongs to
	 * @param location the location where this statement is defined within the
	 *                     source file
	 * @param open     the open block with which this close block matches
	 */
	public CloseBlock(CFG cfg, CodeLocation location, OpenBlock open) {
		super(cfg, location);
		this.open = open;
		this.redeclareds = new HashSet<>();
	}

	@Override
	public <V> boolean accept(GraphVisitor<CFG, Statement, Edge, V> visitor, V tool) {
		return visitor.visit(tool, getCFG(), this);
	}

	@Override
	protected int compareSameClass(Statement o) {
		return 0; // nothing else to compare
	}

	@Override
	public String toString() {
		return "Close block: " + open.getLocation();
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + ((open == null) ? 0 : open.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!super.equals(obj))
			return false;
		if (getClass() != obj.getClass())
			return false;
		CloseBlock other = (CloseBlock) obj;
		if (open == null) {
			if (other.open != null)
				return false;
		} else if (!open.equals(other.open))
			return false;
		return true;
	}

	/**
	 * Semantics of an close block is to restore the values of open block after
	 * the block (e.g., about variable re-declarations).
	 */
	@Override
	public <A extends AbstractLattice<A>, D extends AbstractDomain<A>> AnalysisState<A> forwardSemantics(
			AnalysisState<A> entryState, InterproceduralAnalysis<A, D> interprocedural, StatementStore<A> expressions)
			throws SemanticException {
		// The close block does not compute any symbolic expression, so it
		// returns just popping the scope on the analysis state in case of redeclared variables
		AnalysisState<A> res = entryState;
		AnalysisState<A> popScope = entryState.popScope(new ScopeToken(open), this);
		ExpressionSet exprs = popScope.getExecution().getComputedExpressions();
		
		for(VariableRef ref : redeclareds) {
			Lattice<?> info = popScope.getExecutionInfo(ref.getVariable().getName());
			res = res.storeExecutionInfo(ref.getVariable().getName(), info);
		}
		return res;

	}
}
