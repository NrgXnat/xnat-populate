package org.nrg.populate.tcia.filter

import org.nrg.populate.tcia.TciaProcessor
import org.nrg.populate.tcia.TciaStudy

abstract class TciaStudyFilter extends TciaDataFilter<TciaStudy> {

    boolean requiresSeriesData

    TciaStudyFilter(boolean seriesDataRequired) {
        requiresSeriesData = seriesDataRequired
    }

    abstract void partialFilter(TciaProcessor tciaProcessor, List<TciaStudy> studies)

}
