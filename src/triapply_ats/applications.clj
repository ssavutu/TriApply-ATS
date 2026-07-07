(ns triapply-ats.applications
  (:require
   [clojure.edn :as edn]
   [clojure.string :as str]
   [triapply-ats.storage.local :as storage]))

(defn- parse-application [application-edn]
  (try
    (let [application (edn/read-string application-edn)]
      (when (map? application)
        application))
    (catch Exception _
      nil)))

(defn submit! [storage-root params]
  (when-not (str/blank? (get params "application-edn"))
    (when-let [application (parse-application (get params "application-edn"))]
      (storage/persist-submission! storage-root
                                   (assoc params "application-edn" application)))))

(defn list-summaries [storage-root]
  (storage/list-application-summaries storage-root))
