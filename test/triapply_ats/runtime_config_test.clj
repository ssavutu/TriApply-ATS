(ns triapply-ats.runtime-config-test
  (:require
   [clojure.test :refer [deftest is]]
   [triapply-ats.runtime-config :as runtime-config]))

(deftest parses-deployment-port
  (is (= 8080 (runtime-config/parse-http-port "8080")))
  (is (thrown? clojure.lang.ExceptionInfo
               (runtime-config/parse-http-port "invalid"))))
