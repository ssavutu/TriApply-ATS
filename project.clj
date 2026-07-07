(defproject triapply-ats "0.1.0-SNAPSHOT"
  :description "Application tracking API and reviewer service for The Triangle"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.12.2"]
                 [reagent "2.0.1"]
                 [org.apache.tika/tika-core "3.3.1"]
                 [org.apache.tika/tika-parsers-standard-package "3.3.1"]
                 [ring/ring-core "1.15.2"]
                 [ring/ring-jetty-adapter "1.15.2"]
                 [metosin/reitit-ring "0.9.1"]]
  :main ^:skip-aot triapply-ats.main
  :target-path "target/%s"
  :profiles {:dev {:source-paths ["src-cljs"]
                   :dependencies [[thheller/shadow-cljs "3.4.11"]]}
             :uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
