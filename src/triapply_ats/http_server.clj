(ns triapply-ats.http-server
  (:require
   [reitit.ring :as ring]
   [ring.adapter.jetty :refer [run-jetty]]
   [ring.middleware.content-type :refer [wrap-content-type]]
   [ring.middleware.multipart-params :refer [wrap-multipart-params]]
   [ring.middleware.params :refer [wrap-params]]
   [triapply-ats.applications :as applications]
   [triapply-ats.runtime-config :as runtime-config])
  (:import [org.eclipse.jetty.server Server]))

(def max-upload-size (* 10 1024 1024))

(defn- json-response [status body]
  {:status status
   :headers {"Content-Type" "application/json; charset=utf-8"}
   :body body})

(defn- edn-response [status body]
  {:status status
   :headers {"Content-Type" "application/edn; charset=utf-8"}
   :body (pr-str body)})

(defn- health-handler [_]
  (json-response 200 "{\"status\":\"ok\"}"))

(defn- html-response [status body]
  {:status status
   :headers {"Content-Type" "text/html; charset=utf-8"}
   :body body})

(defn- reviewer-handler [_]
  (html-response
   200
   (str "<!doctype html>"
        "<html lang=\"en\">"
        "<head>"
        "<meta charset=\"utf-8\">"
        "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
        "<title>TriApply ATS</title>"
        "<link rel=\"icon\" type=\"image/x-icon\" href=\"/favicon.ico\">"
        "<script src=\"https://cdn.tailwindcss.com\"></script>"
        "</head>"
        "<body>"
        "<div id=\"app\"></div>"
        "<script src=\"/js/ats.js\"></script>"
        "</body>"
        "</html>")))

(defn- create-application-handler [submit-application!]
  (fn [{:keys [params]}]
    (try
      (if-let [submission (submit-application! params)]
        (json-response
         201
         (format "{\"accepted\":true,\"id\":\"%s\"}" (:id submission)))
        (json-response
         400
         "{\"error\":\"invalid_application\",\"message\":\"Application payload is required.\"}"))
      (catch Exception _
        (json-response
         500
         "{\"error\":\"submission_failed\",\"message\":\"Application could not be stored.\"}")))))

(defn- list-applications-handler [list-applications]
  (fn [_]
    (try
      (edn-response 200 {:applications (list-applications)})
      (catch Exception _
        (edn-response 500 {:error :applications_unavailable})))))

(defn make-handler
  ([] (make-handler #(applications/submit! (runtime-config/storage-root) %)
                    #(applications/list-summaries (runtime-config/storage-root))))
  ([submit-application! list-applications]
   (ring/ring-handler
    (ring/router
     [["/health" {:get health-handler}]
      ["/reviewer" {:get reviewer-handler}]
      ["/api/v1/reviewer/applications" {:get (list-applications-handler list-applications)}]
      ["/api/v1/applications" {:post (create-application-handler submit-application!)}]])
    (ring/routes
     (ring/create-resource-handler {:path "/"})
     (ring/create-default-handler
      {:not-found (fn [_]
                    (json-response 404 "{\"error\":\"not_found\"}"))
       :method-not-allowed (fn [_]
                             (json-response 405 "{\"error\":\"method_not_allowed\"}"))})))))

(def handler
  (make-handler))

(def app
  (-> #'handler
      (wrap-multipart-params {:max-file-size max-upload-size
                              :max-file-count 50})
      wrap-params
      wrap-content-type))

(defonce server (atom nil))

(defn stop-server []
  (when-let [^Server running-server @server]
    (.stop running-server)
    (reset! server nil)))

(defn start-server
  ([] (start-server 4322))
  ([port]
   (reset! server
           (run-jetty #'app {:port port :join? false}))))
