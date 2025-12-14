ARG BUILD_FROM
FROM $BUILD_FROM

# Lets just use latest-greatest and avoid double-downloading
ENV JBANG_DEFAULT_JAVA_VERSION=25
RUN curl -Ls https://sh.jbang.dev | bash -s - app setup

#COPY jbang.jar /root/.jbang/bin/jbang.jar

# Need to use this as current jbang does not properly honor JBANG_DEFAULT_JAVA_VERSION on alpinelinux
#RUN /root/.jbang/bin/jbang jdk --verbose default 25
 
# Add jbangw that will source the environment and run jbang with the command
ADD jbangw /jbangw
RUN chmod +x /jbangw

# Copy sources and build  
ADD main.java /app/main.java

# Optimization to not having to build on run
RUN source /root/.bashrc && /root/.jbang/bin/jbang build /app

CMD [ "/jbangw", "/app" ]

