(ns triapply-ats.main
  (:require
   [triapply-ats.http-server :as http-server]
   [triapply-ats.runtime-config :as runtime-config])
  (:gen-class))

(defn -main [& _]
  (let [port (runtime-config/http-port)]
    (http-server/start-server port)
    (println (str "TriApply ATS listening on http://localhost:" port))))
