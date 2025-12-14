## Example of JBang based add-on for Home Assistant

This is a work in progress example of a JBang based add-on for Home Assistant. Will enhance over time as still figuring out how to best use JBang in Home Assistant. You dont even
need the `main.java` file, you can just use any maven coordinates you want to run.

The current example is a simple MQTT client that subscribes to all topics and prints the messages to the console. It is 
just a minimal example for this POC atm ;)

For local development:

See https://developers.home-assistant.io/docs/add-ons/tutorial on how to install and test your add-on in Home Assistant.

Replace Step 1 with cloning this repo into your addon directory:

```
git clone https://github.com/maxandersen/ha_jbang /Volumes/addon/ha_jbang
```

For installation into Home Assistant:

TBD (but basically add this repo)


Manual build locally:

`podman build --build-arg BUILD_FROM="ghcr.io/home-assistant/amd64-base:3.19" --format docker -t my-addon .; podman run -it my-addon:latest`

can use `docker`  too

## Resources

- https://developers.home-assistant.io/docs/add-ons/tutorial/
