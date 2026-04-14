package util

import io.sentry.Hint
import io.sentry.HubAdapter
import io.sentry.SentryEvent
import io.sentry.SentryOptions
import org.slf4j.MDC

import scala.jdk.CollectionConverters.*

type SentryBeforeSendCallback = SentryOptions.BeforeSendCallback

class CompositeBeforeSendCallback(callbacks: SentryBeforeSendCallback*) extends SentryBeforeSendCallback {

  override def execute(event: SentryEvent, hint: Hint): SentryEvent | Null = {
    callbacks.foldLeft(event) { case (acc, callback) => callback.execute(acc, hint) }
  }
}

private val MdcCtxKey = "MDC"

class MDCBeforeSendCallback(
                             private val tagsProvider: () => Set[String] = getContextTags
                           ) extends SentryBeforeSendCallback {

  override def execute(event: SentryEvent, hint: Hint): SentryEvent | Null = {
    val contextMap = Option(MDC.getCopyOfContextMap.asScala).getOrElse(Map.empty)
    val contextTags = tagsProvider()

    val (tags, mdcProperties) = contextMap.filter((_, v: Any) => v != null)
      .partition { case (key, _) => contextTags.contains(key) }

    tags.foreach(event.setTag.tupled)
    if (mdcProperties.nonEmpty && event.getContexts.get(MdcCtxKey) == null) {
      event.getContexts.put(MdcCtxKey, mdcProperties.asJava)
    }

    event
  }

}

class MDCExcludeKeysBeforeSendCallback(
                                        private val excludeKeys: Set[String]
                                      ) extends SentryBeforeSendCallback {

  override def execute(event: SentryEvent, hint: Hint): SentryEvent | Null = {
    val mdcContext = Option(event.getContexts.get(MdcCtxKey).asInstanceOf[java.util.Map[String, String]])

    mdcContext.foreach { ctx =>
      val filteredCtx = ctx.asScala.filterNot { case (key, _) => excludeKeys.contains(key) }.asJava
      event.getContexts.put(MdcCtxKey, filteredCtx)
    }

    event
  }

}

private def getContextTags = () => HubAdapter.getInstance.getOptions.getContextTags.asScala.toSet
