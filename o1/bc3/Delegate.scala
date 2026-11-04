package o1.bc3

import scala.collection.mutable.ListBuffer

/**
  * Allows multiple users to register callbacks that get executed at a specific time
  */
class Delegate:
    private val callbacks: ListBuffer[() => Boolean] = ListBuffer()

    /**
      * @param callback return true to remove on trigger, false to keep for next triggering
      * @return
      */
    def register(callback: () => Boolean) = callbacks.append(callback)
    def trigger() = callbacks.filterInPlace(!_())
    def clear() = callbacks.clear()

end Delegate