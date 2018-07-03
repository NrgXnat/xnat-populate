package org.nrg.populate.tcia.filter.study

import org.nrg.populate.tcia.TciaProcessor
import org.nrg.populate.tcia.TciaStudy
import org.nrg.populate.tcia.filter.TciaDataFilter

abstract class TciaSeriesDependentStudyFilter extends TciaDataFilter<TciaStudy> {

    // Used by some series dependent filters to remove results that are can be calculated as not desired *before* doing expensive series list queries.
    abstract void partialFilter(TciaProcessor tciaProcessor, List<TciaStudy> studies)

}
