package boundaryfixtures.forbiddendependency.transactions;

import boundaryfixtures.forbiddendependency.budgeting.Budgets;

/** Breaks SKEL-06: transactions may use only identity. */
public class Ledger {
    Budgets used;
}
