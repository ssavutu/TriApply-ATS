(ns triapply-ats.http-server-test
  (:require
   [clojure.edn :as edn]
   [clojure.test :refer [deftest is testing]]
   [triapply-ats.http-server :as http-server]))

(deftest explicit-api-routes
  (testing "health reports that the process is ready"
    (let [response (http-server/handler {:request-method :get :uri "/health"})]
      (is (= 200 (:status response)))
      (is (= "application/json; charset=utf-8"
             (get-in response [:headers "Content-Type"])))
      (is (= "{\"status\":\"ok\"}" (:body response)))))

  (testing "reviewer UI shell is served"
    (let [response (http-server/handler {:request-method :get :uri "/reviewer"})]
      (is (= 200 (:status response)))
      (is (= "text/html; charset=utf-8"
             (get-in response [:headers "Content-Type"])))
      (is (re-find #"id=\"app\"" (:body response)))
      (is (re-find #"src=\"/js/ats.js\"" (:body response)))))

  (testing "empty submissions are rejected"
    (is (= 400 (:status
                (http-server/handler
                 {:request-method :post :uri "/api/v1/applications"})))))

  (testing "malformed application metadata is rejected"
    (is (= 400 (:status
                (http-server/handler
                 {:request-method :post
                  :uri "/api/v1/applications"
                  :params {"application-edn" "not edn {"}})))))

  (testing "an injected persistence boundary can accept applications"
    (let [handler (http-server/make-handler (fn [_] {:id "app-123"})
                                            (constantly []))
          response (handler {:request-method :post
                             :uri "/api/v1/applications"
                             :params {"application-edn" "{:answers {}}"}})]
      (is (= 201 (:status response)))
      (is (= "{\"accepted\":true,\"id\":\"app-123\"}" (:body response)))))

  (testing "reviewer application summaries are returned as EDN"
    (let [handler (http-server/make-handler
                   (constantly nil)
                   (constantly [{:id "app-123"
                                 :name "Jane Doe"
                                 :email "jane@drexel.edu"}]))
          response (handler {:request-method :get
                             :uri "/api/v1/reviewer/applications"})]
      (is (= 200 (:status response)))
      (is (= "application/edn; charset=utf-8"
             (get-in response [:headers "Content-Type"])))
      (is (= {:applications [{:id "app-123"
                              :name "Jane Doe"
                              :email "jane@drexel.edu"}]}
             (edn/read-string (:body response))))))

  (testing "unknown routes and methods are explicit"
    (is (= 404 (:status
                (http-server/handler {:request-method :get :uri "/missing"}))))
    (is (= 405 (:status
                (http-server/handler {:request-method :post :uri "/health"}))))))
